package phase2;

import phase1.Equipment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Equipment graph breadth-first search")
class EquipmentLocationGraphTest {
    private EquipmentLocationGraph graph;
    private Equipment oscilloscope;
    private Equipment multimeter;
    private Equipment microscope;

    @BeforeEach
    void setUp() {
        graph = new EquipmentLocationGraph();
        oscilloscope = equipment("EQ-101", "Oscilloscope", "Measurement");
        multimeter = equipment("EQ-102", "Multimeter", "measurement");
        microscope = equipment("EQ-103", "Microscope", "Optics");
        graph.rebuildGraph(new Equipment[] { oscilloscope, multimeter, microscope });
    }

    @Test
    @DisplayName("finds equipment connected through a shared category")
    void searchEquipment_findsConnectedEquipment() {
        assertSame(multimeter, graph.searchEquipment("EQ-102"));
    }

    @Test
    @DisplayName("finds equipment in a separate graph component")
    void searchEquipment_findsEquipmentInSeparateCategory() {
        assertSame(microscope, graph.searchEquipment("EQ-103"));
    }

    @Test
    @DisplayName("matches IDs without regard to case or surrounding spaces")
    void searchEquipment_matchesNormalizedId() {
        assertSame(oscilloscope, graph.searchEquipment("  eq-101 "));
    }

    @Test
    @DisplayName("returns null for empty, null, and unknown IDs")
    void searchEquipment_returnsNullForInvalidOrUnknownId() {
        assertNull(graph.searchEquipment(null));
        assertNull(graph.searchEquipment("  "));
        assertNull(graph.searchEquipment("EQ-999"));
    }

    @Test
    @DisplayName("resets traversal state before each search")
    void searchEquipment_canSearchAfterPreviousSearch() {
        assertSame(multimeter, graph.searchEquipment("EQ-102"));
        assertSame(oscilloscope, graph.searchEquipment("EQ-101"));
    }

    @Test
    @DisplayName("public breadth-first search prints the matching equipment")
    void breadthFirstSearch_printsFoundEquipment() {
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true));
            graph.breadthFirstSearch("EQ-103");
        } finally {
            System.setOut(originalOutput);
        }

        String result = output.toString();
        assertTrue(result.contains("Equipment found in the graph:"));
        assertTrue(result.contains("ID: EQ-103"));
    }

    private static Equipment equipment(String id, String name, String category) {
        return new Equipment(id, name, category, 1, "Available", "Lab");
    }
}
