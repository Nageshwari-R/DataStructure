# Data-structure-project

## Laboratory Equipment Management System

A beginner-friendly Java console project for an MCA I Semester Data Structures course.

The project follows the phases in the project notes. The current program implements:

- Phase 1 linked-list equipment storage and a FIFO request queue.
- Phase 2 binary-tree traversals, binary-search-tree equipment lookup, and a graph of lab locations.
- Phase 3 binary search and insertion sort, with an asymptotic-efficiency comparison.
- Phase 4 greedy allocation of pending equipment requests.
- A Java console interface and a browser interface built with HTML, CSS, and JavaScript.

The data structures and sorting algorithms are implemented manually; the program does not use Java's built-in `LinkedList` or sorting utilities. The browser application persists equipment and request records in MySQL; the console application remains in-memory.

## Project Structure

```text
LaboratoryEquipmentManagementSystem/
|
|-- src/
|   `-- main/
|       `-- java/
|           |-- Main.java
|           |-- EquipmentWebServer.java
|           |-- DatabaseStore.java
|           |-- phase1/
|           |   |-- Equipment.java
|           |   |-- EquipmentNode.java
|           |   |-- EquipmentLinkedList.java
|           |   |-- EquipmentRequest.java
|           |   |-- RequestQueue.java
|           |   `-- AllocationOutcome.java
|           |-- phase2/
|           |   |-- EquipmentBinaryTree.java
|           |   `-- EquipmentLocationGraph.java
|           |-- phase3/
|           |   |-- EquipmentBinarySearchTree.java
|           |   `-- EquipmentAlgorithms.java
|           `-- phase4/
|               |-- GreedyRequestAllocator.java
|               `-- ExpressionEvaluator.java
|-- web/
|   |-- index.html
|   |-- styles.css
|   `-- app.js
`-- README.md
```

## Equipment Details

Each equipment object contains:

- `equipmentId`: unique ID of the equipment.
- `equipmentName`: name of the equipment.
- `category`: type or category of the equipment.
- `quantity`: number of available items or units.
- `availability`: availability description, such as Available or Not Available.
- `location`: laboratory location where the equipment is kept.

Each request contains:

- `requestId`: ID of the request.
- `equipmentId`: ID of the requested equipment.
- `studentName`: name of the student making the request.
- `requestedQuantity`: positive number of units requested.

## Class Explanation

### 1. `Equipment.java`

`Equipment` is a data class. One object represents one laboratory equipment record.

Important parts:

- The six private variables store the equipment details.
- The constructor receives values and stores them in the object.
- `getEquipmentId()` returns the equipment ID. The linked list uses it during searching and deletion.
- `toString()` converts the record into readable text for display.

This class does not manage the list. It only represents the data stored in a list node.

### 2. `EquipmentNode.java`

`EquipmentNode` is the node used by the manually created linked list.

```text
EquipmentNode
|
|-- data: one Equipment object
`-- next: reference to the next EquipmentNode
```

The `data` variable stores an equipment record. The `next` variable stores the address/reference of the next node. If there is no next node, `next` is `null`.

Example:

```text
[Equipment 1 | next] -> [Equipment 2 | next] -> null
```

The `EquipmentNode` constructor receives equipment data and starts the `next` reference as `null`.

### 3. `EquipmentLinkedList.java`

This class manages all equipment nodes. The `head` variable points to the first node in the list.

#### `insertEquipment(Equipment equipment)`

1. Creates a new `EquipmentNode`.
2. If the list is empty, makes the new node the `head`.
3. Otherwise, starts at `head` and moves through the list.
4. Attaches the new node after the last node.

#### `displayEquipment()`

1. Checks whether `head` is `null`.
2. If it is `null`, the list is empty.
3. Otherwise, visits each node from the first node to the last node.
4. Prints the equipment stored in each node.

#### `searchEquipment(String equipmentId)`

1. Starts at the `head` node.
2. Compares the ID in each node with the requested ID.
3. Moves to the next node when the ID does not match.
4. Returns the matching `Equipment` object.
5. Returns `null` if the ID is not found.

The comparison uses `equalsIgnoreCase`, so `E101` and `e101` are treated as the same ID.

#### `deleteEquipment(String equipmentId)`

There are two cases:

- If the first node contains the requested ID, `head` moves to the second node.
- Otherwise, the program finds the node before the matching node and changes its `next` reference to skip the matching node.

For example:

```text
Before: A -> B -> C -> null
Delete B
After:  A ------> C -> null
```

It returns `true` when deletion succeeds and `false` when the equipment is not found.

`toArray()` copies the list records into an array in their current order. Phase 3 sorts this copy, leaving the linked-list inventory unchanged.

### 4. `EquipmentRequest.java`

`EquipmentRequest` stores the information for one equipment request.

- The constructor receives the request ID, equipment ID, and student name.
- `toString()` creates readable output when a request is displayed or processed.

This class only represents request data. The queue operations are implemented in `RequestQueue`.

### 5. `RequestQueue.java`

This class implements a queue using nodes. It has two references:

- `front`: the first request waiting to be processed.
- `rear`: the last request in the queue.

The class has a small private `RequestNode` class. Each request node stores an `EquipmentRequest` and a reference to the next request node.

#### `enqueueRequest(EquipmentRequest request)`

Enqueue means adding a new item to a queue.

1. Creates a new request node.
2. If the queue is empty, both `front` and `rear` point to the new node.
3. Otherwise, attaches the new node after the current `rear`.
4. Moves `rear` to the new node.

New requests are always added at the back.

#### `dequeueRequest()`

Dequeue means removing an item from a queue.

1. Checks whether the queue is empty.
2. Takes the request at `front`.
3. Moves `front` to the next request.
4. If the queue becomes empty, sets `rear` to `null` too.
5. Prints the processed request.

Requests are removed from the front, so the oldest request is processed first.

#### `displayRequests()`

Starts at `front` and prints every pending request until the end of the queue.

#### `isEmpty()`

Returns `true` when `front` is `null`. Otherwise, it returns `false`.

### 6. `EquipmentBinaryTree.java`

This class stores equipment in a complete binary tree. Each new equipment record is placed at the next level-order position, so the tree is not ordered by equipment ID. The tree is kept in sync with the linked-list inventory when equipment is added or deleted.

`displayPreOrder()`, `displayInOrder()`, and `displayPostOrder()` visit each record using the corresponding depth-first traversal:

- Preorder: node, left subtree, right subtree.
- Inorder: left subtree, node, right subtree.
- Postorder: left subtree, right subtree, node.

When a record is deleted, the tree replaces it with the last (deepest, rightmost) record and removes that last node. This preserves the complete-tree shape.

### 7. `EquipmentBinarySearchTree.java`

This class stores the same equipment records in a binary search tree ordered by equipment ID. IDs are compared without regard to letter case. Smaller IDs go to the left; equal or larger IDs go to the right. `searchEquipment()` follows one branch at each step instead of scanning every record, and `deleteEquipment()` handles leaf, one-child, and two-child nodes.

The tree is not self-balancing. Search and update take `O(h)` time, where `h` is the tree height; this is typically `O(log n)` for a balanced tree and can be `O(n)` if the tree becomes skewed.

### 8. `EquipmentLocationGraph.java`

This class models connections between laboratory locations as an undirected graph. Each vertex is a location, and each edge is a direct connection. A manually implemented adjacency list stores the graph; adding a connection adds each location to the other's neighbor list. Repeated connections and connections from a location to itself are rejected.

- `displayGraph()` prints every location and its direct neighbors.
- `breadthFirstTraversal(startingLocation)` uses a manually implemented FIFO queue and a visited flag to visit locations reachable from the selected start. It does not visit disconnected components in the same run.

### 9. `EquipmentAlgorithms.java`

This utility class contains the Phase 3 algorithms:

- `insertionSortById()` sorts an equipment array in ascending, case-insensitive ID order. It uses insertion sort and modifies the supplied array.
- `binarySearchById()` searches an array already sorted by ID. It returns the matching equipment record or `null` when the ID is absent.

The menu creates an array copy from the linked list and insertion-sorts that copy before binary search. This ensures the binary-search precondition is met without changing inventory order.

### 10. `ExpressionEvaluator.java`

This utility evaluates an arithmetic expression written in infix notation. `evaluate(String expression)` scans the expression once and uses two manually implemented array-backed stacks: a value stack for numbers and an operator stack for arithmetic operators and parentheses.

- Supports integer and decimal numbers, whitespace, parentheses, unary `+` and `-`, and the binary `+`, `-`, `*`, and `/` operators.
- Applies normal precedence: unary signs first, multiplication and division next, then addition and subtraction. Parentheses override precedence.
- Applies operators as they are encountered or when a closing parenthesis is reached. The stacks are then drained to produce the final value.
- Rejects empty or malformed expressions, unsupported characters, mismatched parentheses, missing operands, division by zero, and results outside the supported finite numeric range by throwing `IllegalArgumentException`.

Console menu option 18 prompts for an expression and displays its result, or reports the validation error. For an expression of length `n`, evaluation takes `O(n)` time and uses `O(n)` extra space for the stacks.

## Why Use a Linked List?

A linked list stores records as connected nodes. Each node can point to another node. This makes it easy to add and remove equipment records without shifting all the other records.

This project implements the linked list manually so the node and link concepts are visible for learning.

## Why Use a Queue?

Laboratory equipment requests should normally be handled in the order in which students submit them. A queue follows FIFO:

> First In, First Out

For example:

```text
Student A requests first.
Student B requests second.

Queue: Student A -> Student B

First dequeue: Student A
Second dequeue: Student B
```

This is similar to students standing in a line. The student who arrives first is served first.

## `Main.java` Explanation

`Main` is the starting point of the program.

### `main(String[] args)`

1. Creates a `Scanner` for keyboard input.
2. Creates an `EquipmentLinkedList` object.
3. Creates a `RequestQueue` object.
4. Creates an `EquipmentBinaryTree` and an `EquipmentBinarySearchTree` for equipment.
5. Creates an `EquipmentLocationGraph` for laboratory location connections.
6. Repeatedly displays the menu while `running` is `true`.
7. Uses a `switch` statement to call the selected operation.
8. Closes the scanner when the user selects Exit.

### `displayMenu()`

Prints the available menu options, including FIFO processing and the Phase 4 greedy allocator:

1. Add Equipment
2. Display Equipment
3. Search Equipment
4. Delete Equipment
5. Add Equipment Request to Queue
6. Process Next Request
7. Display Pending Requests
8. Display Equipment Tree Traversals
9. Search Equipment Using Binary Search Tree
10. Add Connection Between Lab Locations
11. Display Location Graph
12. Traverse Locations Using BFS
13. Search Equipment Using Binary Search
14. Display Equipment Sorted by ID (Insertion Sort)
15. Compare Algorithm Efficiency
16. Exit
17. Allocate Pending Requests (Greedy)
18. Evaluate Arithmetic Expression Using Stack

### `addEquipment(...)`

Reads the six equipment values from the user, creates an `Equipment` object, and inserts it into the linked list and both equipment trees.

### `searchEquipment(...)`

Reads an equipment ID and calls `searchEquipment()` on the linked list. It prints the record if found.

### `deleteEquipment(...)`

Reads an equipment ID and calls `deleteEquipment()`. It prints a success or not-found message based on the returned Boolean value.

When deletion succeeds, the record is also removed from the Phase 2 binary tree and binary search tree.

### `addRequest(...)`

Reads the request ID, equipment ID, student name, and a positive unit count. It uses Phase 3 insertion sort and binary search to confirm the equipment ID before creating an `EquipmentRequest` and sending it to `enqueueRequest()`. Unknown equipment IDs are rejected.

### `readText(...)`

Prints a message and reads one complete line using `nextLine()`.

### `readInteger(...)`

Reads a whole number safely. If the user enters text or a negative number, it displays an error and asks again.

### Phase 2 menu operations

- Option 8 displays the binary tree in preorder, inorder, and postorder.
- Option 9 searches the ID-ordered binary search tree for an equipment record.
- Option 10 adds an undirected connection between two lab locations.
- Option 11 displays the graph's adjacency lists.
- Option 12 performs a breadth-first traversal from a chosen location.

### Phase 3 menu operations

- Option 13 sorts a copy of the inventory by equipment ID using insertion sort, then searches it using binary search.
- Option 14 displays an insertion-sorted copy of the inventory. The linked-list order is unchanged.
- Option 15 compares search and sorting algorithms using time and extra-space complexity.
- Adding a request also sorts an inventory copy and uses binary search to reject equipment IDs that are not in the inventory.

Binary search itself takes `O(log n)` time and `O(1)` extra space on sorted data. The menu sorts a fresh copy before each search, so the full menu operation also includes insertion sort's `O(n^2)` average and worst-case time. Insertion sort uses `O(1)` extra space; its best-case time is `O(n)`.

### Phase 4: Greedy Allocation (Implemented)

Only the greedy technique is implemented for Phase 4; dynamic programming and backtracking are not included. Each request records a positive number of units. The greedy allocator stably insertion-sorts pending requests by ascending quantity and considers the smallest request first. A request is fulfilled only when its complete quantity is in stock; successful allocations reduce inventory immediately, while unfulfilled requests do not consume stock. Equal-size requests keep their queue arrival order. This strategy is a practical heuristic, not a guarantee of the maximum possible number of fulfilled requests for every combination of quantities.

The allocation sort takes `O(r^2)` time and `O(r)` extra space for `r` pending requests. Looking up inventory for each request uses the existing linked-list search, so the full pass can take `O(r^2 + re)` time for `e` equipment records.

The browser workflow uses the same Java inventory, queue, and allocator. Four sample equipment records are inserted into MySQL only when the inventory table is empty, so they remain available across server restarts.

The web server stores equipment, pending requests, and allocation outcomes in MySQL. The initial sample records are inserted only if the database has no equipment. Request submissions from the HTML form are sent to the Java HTTP API as form data, and the server persists them before returning JSON to the page. MySQL is the database; JSON is the API response format, not the storage layer.

## How the Classes Are Connected

```text
Main
 |-- creates and uses EquipmentLinkedList
 |     `-- stores EquipmentNode objects
 |           `-- each node stores an Equipment object
 |-- keeps EquipmentBinaryTree and EquipmentBinarySearchTree in sync with equipment add/delete
 |-- creates and uses RequestQueue
 |     `-- stores RequestNode objects containing EquipmentRequest objects
 |-- creates and uses EquipmentLocationGraph
 |     `-- stores locations and their adjacency lists
 `-- uses EquipmentAlgorithms for binary search and insertion sort
```

`Main` is responsible for interaction. The data classes store information, while the linked-list, queue, tree, graph, and algorithm classes perform their respective operations.

## How to Compile and Run

Install a JDK (8 or newer) and Maven, then open PowerShell in the project folder. Check that both tools are available:

```powershell
java -version
mvn -version
```

Maven downloads the project dependencies and compiles the Java sources on the first run.

### Console application

```powershell
mvn compile exec:java "-Dexec.mainClass=Main"
```

Follow the menu in the terminal. The console application keeps its data in memory; it does not require MySQL.

### Browser application

The browser application uses MySQL. Install and start MySQL 8.0.16 or newer before launching it. From PowerShell in the project folder, set the connection details for your local MySQL account:

```powershell
$env:LAB_EQUIPMENT_DB_URL = "jdbc:mysql://localhost:3306/lab_equipment?createDatabaseIfNotExist=true&serverTimezone=UTC"
$env:LAB_EQUIPMENT_DB_USER = "root"
```

If `LAB_EQUIPMENT_DB_PASSWORD` is set, the server uses it. Otherwise, it securely prompts for the MySQL password in the terminal without displaying the characters as you type. The JDBC URL connects to the local MySQL server on port 3306 and creates `lab_equipment` if it does not exist. The MySQL server must be running, and the configured account must have permission to create databases and tables and read/write rows. Alternatively, initialize the database with `data/DatabaseStore.sql` and use an account with access to that database. The project uses MySQL Connector/J and supports MySQL 8.0.16 or newer.

Run the server from this interactive terminal so it can prompt for the MySQL password if needed:

```powershell
mvn compile exec:java "-Dexec.mainClass=EquipmentWebServer"
```

Keep the terminal open while using the app. Open `http://localhost:8080` and sign in with username `admin` and password `admin`. These credentials are for local/demo use only; do not expose the server publicly with this password. To use a different port, pass it as an application argument, for example:

```powershell
mvn compile exec:java "-Dexec.mainClass=EquipmentWebServer" "-Dexec.args=8081"
```

Then open `http://localhost:8081`. Press `Ctrl+C` in the terminal to stop the server. The dashboard and its API require a valid sign-in session, which expires after eight hours. The browser workflow reloads saved inventory and pending requests after a restart; completed and rejected requests remain recorded in MySQL.

### VS Code

1. Open the project folder in VS Code.
2. Open the integrated terminal and run the Maven command for the console or browser application above.
3. Run the browser application from the integrated terminal rather than VS Code's direct **Run Java** action on `EquipmentWebServer.java`. The server uses the JDK's `com.sun.net.httpserver` API and needs the MySQL environment settings and interactive password prompt described above.

## Sample Input and Output

The user can enter the following sequence:

```text
1
E101
Microscope
Optics
4
Available
Lab A
1
E102
Camera
Imaging
2
Available
Lab B
5
R1
E101
Student A
2
5
R2
E102
Student B
1
6
7
18
2 + 3 * (4 - 1)
16
```

Meaning:

- Add two equipment records and their available quantities.
- Add request `R1` for two `E101` units from Student A.
- Add request `R2` for one `E102` unit from Student B.
- Process the next request.
- Display remaining requests.
- Evaluate an arithmetic expression using the stack implementation.
- Exit.

Important output:

```text
Request added to the queue.
Request added to the queue.
Processed request: Request ID: R1, Equipment ID: E101, Student: Student A, Units requested: 2
Request ID: R2, Equipment ID: E102, Student: Student B, Units requested: 1
Result: 11.0
Thank you for using the system.
```

This demonstrates FIFO request handling and stack-based expression evaluation.

## Project Phases

The following list summarizes the requirements from the project notes and their implementation.

### Phase 1: Linear Data Structures (Implemented)

1. Define the project's input data: laboratory equipment and student equipment requests.
2. Implement a linked list for equipment storage.
3. Perform basic insertion, deletion, search, and display operations.
4. Implement a stack or queue using a linked list. This project implements the request queue.
5. Apply a stack to a simple expression-related operation. `ExpressionEvaluator` uses value and operator stacks to evaluate arithmetic expressions.

### Phase 2: Hierarchical and Graph Structures (Implemented)

1. Store equipment in a binary tree for structured data storage.
2. Perform preorder, inorder, and postorder tree traversals.
3. Use a binary search tree for efficient equipment-ID access.
4. Represent connections between lab locations as an adjacency-list graph.
5. Perform a simple graph traversal. This project uses breadth-first search (BFS).

Equipment added or deleted through the menu is reflected in both equipment trees. Graph connections are entered separately because they describe relationships between locations, not equipment records.

### Phase 3: Search and Sorting (Implemented)

1. Implement binary search. The existing linked-list search remains a linear scan; no separate Phase 3 linear-search implementation was added.
2. Apply insertion sort. Merge sort and quick sort are not implemented.
3. Compare search and sorting algorithms using asymptotic time and extra-space complexity.

Binary search requires equipment records sorted by ID. The menu insertion-sorts a copy of the linked-list data before searching, so the original inventory order is preserved. The efficiency comparison includes both the selected implementations and the alternative algorithms named in the project notes.

### Phase 4: Greedy Request Allocation (Implemented)

1. Record the requested number of units with each equipment request.
2. Drain the pending queue and stably insertion-sort its requests by ascending requested quantity. Equal-size requests retain their queue arrival order.
3. Consider the smallest request first. Allocate it only when the equipment exists and the full requested quantity is in stock.
4. Subtract allocated units from inventory immediately. Requests that cannot be fully fulfilled do not reduce stock.
5. Report an outcome for each processed request, including the remaining stock when the equipment is present.

Use option 17, **Allocate Pending Requests (Greedy)**, in the console menu, or the allocation control in the browser dashboard. This is a greedy heuristic: prioritizing smaller requests can fulfill more requests in some cases, but does not guarantee the maximum number of fulfilled requests for every inventory and request set. Dynamic programming and backtracking are not implemented.

For `r` pending requests and `e` equipment records, sorting takes `O(r^2)` time and `O(r)` extra space. The linked-list inventory search for each request makes the complete allocation pass `O(r^2 + re)` in the worst case.
