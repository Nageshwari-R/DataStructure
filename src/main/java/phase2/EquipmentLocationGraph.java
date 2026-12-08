package phase2;

import phase1.Equipment;

/**
 * Represents equipment records as an undirected graph, connecting records in the same category.
 */
public class EquipmentLocationGraph {
    private static class Vertex {
        Equipment equipment;
        Neighbor neighbors;
        Vertex next;
        boolean visited;

        Vertex(Equipment equipment) {
            this.equipment = equipment;
        }
    }

    private static class Neighbor {
        Vertex vertex;
        Neighbor next;

        Neighbor(Vertex vertex, Neighbor next) {
            this.vertex = vertex;
            this.next = next;
        }
    }

    private static class QueueNode {
        Vertex vertex;
        QueueNode next;

        QueueNode(Vertex vertex) {
            this.vertex = vertex;
        }
    }

    private Vertex vertices;

    /**
     * Rebuilds the graph from equipment records, connecting equipment in the same category.
     *
     * @param equipmentRecords the current equipment inventory
     */
    public void rebuildGraph(Equipment[] equipmentRecords) {
        vertices = null;
        if (equipmentRecords == null) {
            return;
        }

        for (Equipment equipment : equipmentRecords) {
            if (equipment != null) {
                Vertex created = new Vertex(equipment);
                created.next = vertices;
                vertices = created;
            }
        }

        for (Vertex first = vertices; first != null; first = first.next) {
            for (Vertex second = first.next; second != null; second = second.next) {
                String firstCategory = first.equipment.getCategory();
                String secondCategory = second.equipment.getCategory();
                if (firstCategory != null && secondCategory != null
                        && !firstCategory.trim().isEmpty()
                        && firstCategory.trim().equalsIgnoreCase(secondCategory.trim())) {
                    first.neighbors = new Neighbor(second, first.neighbors);
                    second.neighbors = new Neighbor(first, second.neighbors);
                }
            }
        }
    }

    /** Prints each equipment record and the IDs of its directly connected records. */
    public void displayGraph() {
        if (vertices == null) {
            System.out.println("No equipment records are available in the graph.");
            return;
        }

        for (Vertex current = vertices; current != null; current = current.next) {
            System.out.print(current.equipment.getEquipmentId() + " ("
                    + current.equipment.getEquipmentName() + ") ->");
            for (Neighbor neighbor = current.neighbors; neighbor != null; neighbor = neighbor.next) {
                System.out.print(" " + neighbor.vertex.equipment.getEquipmentId());
            }
            System.out.println();
        }
    }

    /**
     * Finds an equipment record by ID using breadth-first search across graph components.
     *
     * @param equipmentId the equipment ID to find
     * @return the matching equipment record, or {@code null} when it is not found
     */
    public Equipment searchEquipment(String equipmentId) {
        if (equipmentId == null || equipmentId.trim().isEmpty()) {
            return null;
        }

        resetVisited();
        for (Vertex componentStart = vertices; componentStart != null;
                componentStart = componentStart.next) {
            if (componentStart.visited) {
                continue;
            }

            QueueNode front = new QueueNode(componentStart);
            QueueNode rear = front;
            componentStart.visited = true;

            while (front != null) {
                Vertex current = front.vertex;
                if (current.equipment.getEquipmentId().equalsIgnoreCase(equipmentId.trim())) {
                    return current.equipment;
                }

                front = front.next;
                if (front == null) {
                    rear = null;
                }

                for (Neighbor neighbor = current.neighbors; neighbor != null;
                        neighbor = neighbor.next) {
                    if (!neighbor.vertex.visited) {
                        neighbor.vertex.visited = true;
                        QueueNode queued = new QueueNode(neighbor.vertex);
                        if (rear == null) {
                            front = queued;
                            rear = queued;
                        } else {
                            rear.next = queued;
                            rear = queued;
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Searches for equipment by ID using breadth-first search and prints the result.
     *
     * @param equipmentId the equipment ID to find
     */
    public void breadthFirstSearch(String equipmentId) {
        Equipment equipment = searchEquipment(equipmentId);
        if (equipment == null) {
            System.out.println("Equipment not found in the graph.");
        } else {
            System.out.println("Equipment found in the graph:");
            System.out.println(equipment);
        }
    }

    private void resetVisited() {
        for (Vertex current = vertices; current != null; current = current.next) {
            current.visited = false;
        }
    }
}
