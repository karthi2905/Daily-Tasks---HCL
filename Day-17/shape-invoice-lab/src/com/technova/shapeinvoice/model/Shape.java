package com.technova.shapeinvoice.model;

/**
 * Closed geometric shape hierarchy enabling exhaustive pattern-matching switch expressions.
 */
public sealed interface Shape permits Circle, Rectangle, Triangle {
}
