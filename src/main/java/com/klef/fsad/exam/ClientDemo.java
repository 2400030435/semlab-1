package com.klef.fsad.exam;

import java.time.LocalDate;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class ClientDemo {

  private static SessionFactory sessionFactory;

  public static void main(String[] args) {
    try {
      Configuration configuration = new Configuration();
      configuration.configure("hibernate.cfg.xml");
      sessionFactory = configuration.buildSessionFactory();

      Scanner scanner = new Scanner(System.in);

      System.out.println("1. Insert Vehicle");
      System.out.println("2. Update Vehicle Name and Status by ID");
      System.out.print("Enter your choice: ");
      int choice = scanner.nextInt();
      scanner.nextLine();

      switch (choice) {
        case 1 -> insertVehicle(scanner);
        case 2 -> updateVehicle(scanner);
        default -> System.out.println("Invalid choice");
      }

      sessionFactory.close();
      scanner.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private static void insertVehicle(Scanner scanner) {
    Session session = null;
    Transaction tx = null;
    try {
      session = sessionFactory.openSession();
      tx = session.beginTransaction();

      Vehicle vehicle = new Vehicle();

      System.out.print("Enter Vehicle Name: ");
      vehicle.setName(scanner.nextLine());

      System.out.print("Enter Description: ");
      vehicle.setDescription(scanner.nextLine());

      System.out.print("Enter Status (e.g., ACTIVE/INACTIVE): ");
      vehicle.setStatus(scanner.nextLine());

      System.out.print("Enter Vehicle Type: ");
      vehicle.setVehicleType(scanner.nextLine());

      System.out.print("Enter Price: ");
      vehicle.setPrice(scanner.nextDouble());
      scanner.nextLine();

      vehicle.setManufacturedDate(LocalDate.now());

      session.persist(vehicle);

      tx.commit();
      System.out.println("Vehicle inserted with ID: " + vehicle.getId());
    } catch (Exception e) {
      if (tx != null) {
        tx.rollback();
      }
      e.printStackTrace();
    } finally {
      if (session != null) {
        session.close();
      }
    }
  }

  private static void updateVehicle(Scanner scanner) {
    Session session = null;
    Transaction tx = null;
    try {
      session = sessionFactory.openSession();
      tx = session.beginTransaction();

      System.out.print("Enter Vehicle ID to update: ");
      long id = scanner.nextLong();
      scanner.nextLine();

      Vehicle vehicle = session.get(Vehicle.class, id);
      if (vehicle == null) {
        System.out.println("Vehicle not found with ID: " + id);
        return;
      }

      System.out.print("Enter new Name: ");
      vehicle.setName(scanner.nextLine());

      System.out.print("Enter new Status: ");
      vehicle.setStatus(scanner.nextLine());

      session.merge(vehicle);
      tx.commit();
      System.out.println("Vehicle updated successfully.");
    } catch (Exception e) {
      if (tx != null) {
        tx.rollback();
      }
      e.printStackTrace();
    } finally {
      if (session != null) {
        session.close();
      }
    }
  }
}

