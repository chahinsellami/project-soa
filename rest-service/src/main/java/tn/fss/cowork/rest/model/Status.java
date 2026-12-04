package tn.fss.cowork.rest.model;

/** MODEL - State of a reservation. Only CONFIRMED reservations block a time slot. */
public enum Status { CONFIRMED, CANCELLED, COMPLETED }
