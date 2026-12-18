(* Presses a control of the running One Bit app by its fixed name, as given in Panels.kt:
     ocaml scripts/press.ml switch.left
   Names: switch.left, switch.right, bench.show_rule, bench.start_over.
   It asks pico-cli for the app's published controls, finds the one whose resource id is the name and clicks it.
   Standard library and Unix only. *)

#directory "+unix";;
#load "unix.cma";;

let app = "top.qubik65536.onebit"

(* A small JSON reader: enough for pico-cli's replies. *)
type json = Null | Bool of bool | Num of float | Str of string | List of json list | Obj of (string * json) list

let parse (s : string) : json =
  let i = ref 0 in
  let n = String.length s in
  let rec skip () = if !i < n && (s.[!i] = ' ' || s.[!i] = '\n' || s.[!i] = '\r' || s.[!i] = '\t') then (incr i; skip ()) in
  let expect c = skip (); if !i < n && s.[!i] = c then incr i else failwith (Printf.sprintf "expected %c at %d" c !i) in
  let str () =
    expect '"';
    let b = Buffer.create 16 in
    while s.[!i] <> '"' do
      (if s.[!i] = '\\' then begin
         incr i;
         match s.[!i] with
         | 'n' -> Buffer.add_char b '\n'
         | 't' -> Buffer.add_char b '\t'
         | 'u' -> Buffer.add_char b '?'; i := !i + 4
         | c -> Buffer.add_char b c
       end else Buffer.add_char b s.[!i]);
      incr i
    done;
    incr i;
    Buffer.contents b
  in
  let rec value () =
    skip ();
    match s.[!i] with
    | '{' ->
        incr i; skip ();
        if s.[!i] = '}' then (incr i; Obj [])
        else
          let rec fields acc =
            let k = str () in
            expect ':';
            let v = value () in
            skip ();
            if s.[!i] = ',' then (incr i; skip (); fields ((k, v) :: acc)) else (expect '}'; Obj (List.rev ((k, v) :: acc)))
          in
          fields []
    | '[' ->
        incr i; skip ();
        if s.[!i] = ']' then (incr i; List [])
        else
          let rec items acc =
            let v = value () in
            skip ();
            if s.[!i] = ',' then (incr i; items (v :: acc)) else (expect ']'; List (List.rev (v :: acc)))
          in
          items []
    | '"' -> Str (str ())
    | 't' -> i := !i + 4; Bool true
    | 'f' -> i := !i + 5; Bool false
    | 'n' -> i := !i + 4; Null
    | _ ->
        let start = !i in
        while !i < n && (match s.[!i] with '0' .. '9' | '-' | '+' | '.' | 'e' | 'E' -> true | _ -> false) do incr i done;
        Num (float_of_string (String.sub s start (!i - start)))
  in
  (* pico-cli may print a notice before its JSON. *)
  i := String.index s '{';
  value ()

let field k = function Obj kv -> List.assoc k kv | _ -> raise Not_found
let list = function List l -> l | _ -> raise Not_found
let text = function Str s -> s | Num f when Float.is_integer f -> string_of_int (int_of_float f) | _ -> raise Not_found

let output_of (command : string) : string =
  let ic = Unix.open_process_in command in
  let out = In_channel.input_all ic in
  ignore (Unix.close_process_in ic);
  out

(* The node and click action of the control named [name], if the app shows it. *)
let find (name : string) : (string * string) option =
  let reply = parse (output_of (Printf.sprintf "pico-cli interact query --package %s --limit 100 --format json" app)) in
  let controls = try list (field "controls" (field "data" reply)) with Not_found -> [] in
  let named c = try text (field "resourceId" c) = name with Not_found -> false in
  match List.find_opt named controls with
  | None -> None
  | Some c ->
      let click a = try text (field "key" a) = "click" with Not_found -> false in
      Option.map (fun a -> (text (field "node" c), text (field "id" a))) (List.find_opt click (list (field "actions" c)))

let () =
  let name = Sys.argv.(1) in
  match find name with
  | None -> prerr_endline (name ^ ": not there"); exit 1
  | Some (node, action) ->
      let reply = parse (output_of (Printf.sprintf "pico-cli interact perform --package %s --node %s --action-id %s --format json" app node action)) in
      let status = try text (field "tool_status" reply) with Not_found -> "?" in
      print_endline (name ^ ": " ^ status);
      if status <> "SUCCESS" then exit 1
