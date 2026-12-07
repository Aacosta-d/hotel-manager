package com.aacosta.hotel;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.service.AccountService;
import com.aacosta.hotel.service.GuestService;
import com.aacosta.hotel.service.ReservationService;
import com.aacosta.hotel.service.RoomService;

/** Everything the screens need to talk to the hotel. */
public record Services(AccountService accounts, GuestService guests, RoomService rooms, ReservationService reservations) {
    public Services(Database db) {
        this(new AccountService(db), new GuestService(db), new RoomService(db), new ReservationService(db));
    }
}
