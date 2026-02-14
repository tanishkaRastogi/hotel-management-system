package com.Capgemini.hotel_management_system.main;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.Capgemini.hotel_management_system.entity.Booking;
import com.Capgemini.hotel_management_system.util.HibernateUtil;

public class HotelApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        while (true) {

            System.out.println("\n1. Add Booking");
            System.out.println("2. View All Bookings");
            System.out.println("3. Update Booking");
            System.out.println("4. Delete Booking");
            System.out.println("5. Exit");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    tx = session.beginTransaction();

                    System.out.println("Enter Customer Name:");
                    String name = sc.nextLine();

                    System.out.println("Enter Room Type (Standard/Deluxe/Suite):");
                    String room = sc.nextLine();

                    System.out.println("Enter Check In Date (YYYY-MM-DD):");
                    String in = sc.nextLine();

                    System.out.println("Enter Check Out Date (YYYY-MM-DD):");
                    String out = sc.nextLine();

                    Booking booking = new Booking(name, room, in, out);

                    double amount = calculateAmount(room, in, out);
                    booking.setTotalAmount(amount);

                    session.save(booking);
                    tx.commit();

                    System.out.println("Booking Added Successfully!");
                    break;

                case 2:
                    List<Booking> list = session.createQuery("from Booking", Booking.class).list();
                    for (Booking b : list) {
                        System.out.println(b.getBookingId() + " "
                                + b.getCustomerName() + " "
                                + b.getRoomType() + " "
                                + b.getTotalAmount());
                    }
                    break;

                case 3:
                    tx = session.beginTransaction();

                    System.out.println("Enter Booking ID:");
                    int id = sc.nextInt();

                    Booking b = session.get(Booking.class, id);

                    if (b != null) {
                        sc.nextLine();
                        System.out.println("Enter New Room Type:");
                        String newRoom = sc.nextLine();

                        b.setRoomType(newRoom);
                        b.setTotalAmount(calculateAmount(newRoom,
                                b.getCheckInDate(), b.getCheckOutDate()));

                        session.update(b);
                        tx.commit();
                        System.out.println("Updated Successfully!");
                    } else {
                        System.out.println("Booking not found!");
                    }
                    break;

                case 4:
                    tx = session.beginTransaction();

                    System.out.println("Enter Booking ID:");
                    int deleteId = sc.nextInt();

                    Booking del = session.get(Booking.class, deleteId);
                    if (del != null) {
                        session.delete(del);
                        tx.commit();
                        System.out.println("Deleted Successfully!");
                    } else {
                        System.out.println("Booking not found!");
                    }
                    break;

                case 5:
                    session.close();
                    System.exit(0);
            }
        }
    }

    private static double calculateAmount(String roomType,
                                          String in, String out) {

        int price = 0;

        switch (roomType) {
            case "Standard": price = 2000; break;
            case "Deluxe": price = 3500; break;
            case "Suite": price = 5000; break;
        }

        LocalDate checkIn = LocalDate.parse(in);
        LocalDate checkOut = LocalDate.parse(out);

        long days = ChronoUnit.DAYS.between(checkIn, checkOut);

        return days * price;
    }
}
