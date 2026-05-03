package pl.lucki.furniture_api.domain.job;

public enum JobCategoryEnum {
    BOARD_CUTTING,
    MILLING,
    ASSEMBLY,
    EDGE_BANDING,
    // Countertop cutting - różne typy w zależności od materiału
    COUNTERTOP_CUTTING_LAMINATE,     // Cięcie blatu laminowanego
    COUNTERTOP_CUTTING_WOOD,         // Cięcie blatu drewnianego
    COUNTERTOP_CUTTING_STONE,        // Cięcie blatu kamiennego
    COUNTERTOP_CUTTING_COMPOSITE,    // Cięcie blatu z konglomeratu/kompaktu
    COUNTERTOP_MITER_CUT,            // Cięcie na łyżwę (skos 45°)
    // Plinth cutting
    PLINTH_CUTTING                   // Cięcie cokołu
}
