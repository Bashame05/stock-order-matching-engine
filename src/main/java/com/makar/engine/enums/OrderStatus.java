package com.makar.engine.enums;

public enum OrderStatus {
    //accepted, no trades happened, the whole order rests in the book
    NEW,
    //some of the order was satisfied with a trade and the remaining incoming order was rested
    PARTIALLY_FILLED,
    //the order was completely filled and nothing was rested
    FILLED,
    //market order leftover was discarded, nothing rests
    DROPPED
}
