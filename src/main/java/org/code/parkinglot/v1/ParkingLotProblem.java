package org.code.parkinglot.v1;

/*
 *  Parking Lot System
 *  Functional Requirements
 * - support multiple parking floors - multi-level parking floors
 * - support multiple vehicle types : Bike, Car, Truck, etc
 * - support multiple types of parking spots
 * - Parking Lot should support different types of parking strategy
 * - parking lot should support multiple entry exit gates
 * - EntryGate should trigger the parking of vehicle and generate the ticket
 * - ExitGate should generate Bill and collect the payment.
 *
 *
 *
 * -- Display available parking spots on the screen -- Observer pattern -- (extended thing which you can show)
 *
 * Non-Functional Requirements
 *  - Thread Safety
 *  - Extensibility
 *  - Correctness (ticket should show the correct status and parking should be done)
 *  - Maintainability
 *
 *
 * CoreEntities
 *  - ParkingLot
 *  - ParkingFloor
 *  - ParkingSpot
 *  - ParkingSpotType
 *  - Vehicle
 *  - VehicleType
 *  - EntryGate
 *  - ExitGate
 *  - ParkingTicket
 *  - ParkingStrategy
 *  - PricingStrategy
 * - PaymentService
 *  NOTE: relationship is after listing the Core Entities
 * */

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

enum VehicleType {
    CAR, TWO_WHEELER, TRUCK
}

enum ParkingSpotType {
    CAR, TWO_WHEELER, TRUCK
}

enum TicketStatus {
    ACTIVE, PAYMENT_PENDING, CLOSED
}

class Vehicle {
    private final String registrationNo;
    private final VehicleType vehicleType;

    public Vehicle(String registrationNo, VehicleType vehicleType) {
        if (registrationNo == null || registrationNo.isBlank()) {
            throw new IllegalArgumentException("Registration number is required");
        }
        this.registrationNo = registrationNo;
        this.vehicleType = Objects.requireNonNull(vehicleType);
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}

class EntryGate {
    private final int gateNumber;
    private final ParkingLot parkingLot;

    public EntryGate(int gateNumber, ParkingLot parkingLot) {
        this.gateNumber = gateNumber;
        this.parkingLot = parkingLot;
    }

    // step 1 : based on the parking strategy, park vehicle
    // step 2 : if parking spot available, park vehicle
    // step 3 : if vehicle parked, return a parking ticket.
    public ParkingTicket parkVehicle(Vehicle vehicle) {
        return parkingLot.parkVehicle(vehicle);
    }

    public int getGateNumber() {
        return gateNumber;
    }
}

class ExitGate {
    private final int gateNumber;
    private final ParkingLot parkingLot;

    public ExitGate(int gateNumber, ParkingLot parkingLot) {
        this.gateNumber = gateNumber;
        this.parkingLot = parkingLot;
    }

    public boolean exitVehicle(Vehicle vehicle) {
        return parkingLot.exitVehicle(vehicle);
    }
}

class ParkingSpot {
    private final String id;
    private final ParkingSpotType spotType;
    private Vehicle vehicle;

    public ParkingSpot(String id, ParkingSpotType spotType) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Spot ID is required");
        }
        this.id = id;
        this.spotType = Objects.requireNonNull(spotType);
    }

    public synchronized boolean isFree() {
        return vehicle == null;
    }

    public synchronized boolean parkVehicle(Vehicle vehicleToBeParked) {
        if (!isFree() || vehicleToBeParked == null) {
            return false;
        }
        this.vehicle = vehicleToBeParked;
        return true;
    }

    public synchronized void unparkVehicle() {
        this.vehicle = null;
    }

    public String getId() {
        return id;
    }

    public ParkingSpotType getSpotType() {
        return spotType;
    }

    public synchronized Vehicle getVehicle() {
        return vehicle;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        ParkingSpot that = (ParkingSpot) o;
        return id.equals(that.id) && spotType == that.spotType;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + spotType.hashCode();
        return result;
    }
}

class ParkingFloor {
    private final int floorNo;
    private final Map<ParkingSpotType, List<ParkingSpot>> parkingSpots;

    public ParkingFloor(int floorNo) {
        this.floorNo = floorNo;
        this.parkingSpots = new HashMap<>();
    }

    public synchronized void addParkingSpot(ParkingSpot parkingSpot) {
        if (parkingSpot == null) {
            return;
        }

        List<ParkingSpot> parkingSpotsList = parkingSpots.getOrDefault(parkingSpot.getSpotType(), new ArrayList<>());
        if (!parkingSpotsList.contains(parkingSpot)) {
            parkingSpotsList.add(parkingSpot);
            parkingSpots.put(parkingSpot.getSpotType(), parkingSpotsList);
        }
    }

    public synchronized void removeParkingSpot(ParkingSpot parkingSpot) {
        if (parkingSpot == null) {
            return;
        }

        List<ParkingSpot> parkingSpotsList = parkingSpots.getOrDefault(parkingSpot.getSpotType(), null);
        if (parkingSpotsList != null) {
            parkingSpotsList.remove(parkingSpot);
        }
    }

    public synchronized ParkingSpot getAvailableParkingSpot(ParkingSpotType spotType) {
        List<ParkingSpot> spotList = parkingSpots.get(spotType);

        if (spotList == null) {
            return null;
        }

        for (ParkingSpot spot : spotList) {
            if (spot.isFree()) {
                return spot;
            }
        }
        return null;
    }
}

interface ParkingStrategy {
    ParkingSpot getSlot(List<ParkingFloor> parkingFloors, Vehicle vehicle);
}

class FirstAvailableParkingParkingStrategy implements ParkingStrategy {

    @Override
    public ParkingSpot getSlot(List<ParkingFloor> parkingFloors, Vehicle vehicle) {
        ParkingSpotType spotType = getSpotType(vehicle);

        for (ParkingFloor floor : parkingFloors) {
            ParkingSpot spot = floor.getAvailableParkingSpot(spotType);

            if (spot != null) {
                return spot;
            }
        }
        return null;
    }

    private ParkingSpotType getSpotType(Vehicle vehicle) {
        return switch (vehicle.getVehicleType()) {
            case CAR -> ParkingSpotType.CAR;
            case TWO_WHEELER -> ParkingSpotType.TWO_WHEELER;
            case TRUCK -> ParkingSpotType.TRUCK;
        };
    }
}

interface PricingStrategy {
    double calculateParkingFees(ParkingTicket ticket);
}

class HourlyPricingStrategy implements PricingStrategy {
    private static final double FIRST_HOUR_FEE = 30.0;
    private static final double ADDITIONAL_HOUR_FEE = 20.0;

    @Override
    public double calculateParkingFees(ParkingTicket ticket) {
        LocalDateTime entryTime = ticket.getEntryTime();
        LocalDateTime exitTime = LocalDateTime.now();

        Long totalMinutes = Duration.between(entryTime, exitTime).toMinutes();

        // Charge atleast one hour
        long totalHours = Math.max(1, (totalMinutes + 59) / 60);

        if (totalHours == 1) {
            return FIRST_HOUR_FEE;
        } else {
            return FIRST_HOUR_FEE + (totalHours - 1) * ADDITIONAL_HOUR_FEE;
        }
    }
}

class VehicleBasedPricingStrategy implements PricingStrategy {

    @Override
    public double calculateParkingFees(ParkingTicket ticket) {

        VehicleType vehicleType = ticket.getVehicle().getVehicleType();

        LocalDateTime entryTime = ticket.getEntryTime();
        LocalDateTime exitTime = LocalDateTime.now();

        long totalMinutes =
                Duration.between(entryTime, exitTime).toMinutes();

        long totalHours = Math.max(1, (totalMinutes + 59) / 60);

        double firstHourFee;
        double additionalHourFee;

        switch (vehicleType) {
            case TWO_WHEELER:
                firstHourFee = 20;
                additionalHourFee = 10;
                break;

            case CAR:
                firstHourFee = 30;
                additionalHourFee = 20;
                break;

            case TRUCK:
                firstHourFee = 50;
                additionalHourFee = 30;
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported vehicle type: " + vehicleType);
        }

        return firstHourFee
                + (totalHours - 1) * additionalHourFee;
    }
}

interface PaymentService {
    boolean makePayment(double amount);
}

class UPIPaymentService implements PaymentService {
    private final String paymentMethod = "UPI";

    @Override
    public boolean makePayment(double amount) {
        System.out.println("Payment of amount " + amount + " done using " + paymentMethod);
        return true;
    }
}

class CardPaymentService implements PaymentService {
    private final String paymentMethod = "Card";

    @Override
    public boolean makePayment(double amount) {
        System.out.println("Payment of amount " + amount + " done using " + paymentMethod);
        return true;
    }
}

class CashPaymentService implements PaymentService {
    private final String paymentMethod = "Cash";

    @Override
    public boolean makePayment(double amount) {
        System.out.println("Payment of amount " + amount + " done using " + paymentMethod);
        return true;
    }
}

class ParkingLot {
    private final String id;
    private final List<ParkingFloor> parkingFloors;
    private final List<EntryGate> entryGates;
    private final List<ExitGate> exitGates;

    private final Map<String, ParkingTicket> activeTickets;
    private final ParkingStrategy parkingStrategy;
    private final PricingStrategy pricingStrategy;
    private final PaymentService paymentService;

    public ParkingLot(String id, ParkingStrategy parkingStrategy,
                      PricingStrategy pricingStrategy, PaymentService paymentService) {
        this.id = id;
        this.parkingStrategy = parkingStrategy;
        this.pricingStrategy = pricingStrategy;
        this.paymentService = paymentService;

        this.parkingFloors = new ArrayList<>();
        this.entryGates = new ArrayList<>();
        this.exitGates = new ArrayList<>();
        this.activeTickets = new HashMap<>();
    }


    public synchronized ParkingTicket parkVehicle(Vehicle vehicleToBeParked) {
        if (vehicleToBeParked == null) {
            return null;
        }

        if (activeTickets.containsKey(vehicleToBeParked.getRegistrationNo())) {
            return null;
        }

        // Find a suitable parking spot
        ParkingSpot parkingSpot = parkingStrategy.getSlot(parkingFloors, vehicleToBeParked);

        if (parkingSpot == null) {
            return null;
        }

        // occupy the selected spot
        boolean parked = parkingSpot.parkVehicle(vehicleToBeParked);

        if (!parked) {
            return null;
        }

        // Generate ticket
        ParkingTicket ticket = createTicket(vehicleToBeParked, parkingSpot);

        // store the active tickets
        activeTickets.put(vehicleToBeParked.getRegistrationNo(), ticket);
        return ticket;
    }

    private ParkingTicket createTicket(Vehicle vehicle, ParkingSpot parkingSpot) {
        String ticketId = UUID.randomUUID().toString();
        ParkingTicket parkingTicket = new ParkingTicket(ticketId, vehicle, parkingSpot);
        return parkingTicket;
    }

    public boolean exitVehicle(Vehicle vehicleToExit) {
        if (vehicleToExit == null) {
            return false;
        }

        ParkingTicket parkingTicket;

        synchronized (this) {
            // Find active ticket
            parkingTicket = activeTickets.get(vehicleToExit.getRegistrationNo());

            if (parkingTicket == null) {
                return false;
            }

            if (!parkingTicket.markPaymentPending()) {
                return false;
            }
        }

        // SECTION 2: Payment outside ParkingLot lock
        try {
            double parkingFee = pricingStrategy.calculateParkingFees(parkingTicket);
            parkingTicket.setParkingFee(parkingFee);

            // process payment
            boolean successfulPayment = paymentService.makePayment(parkingFee);

            if (!successfulPayment) {
                // Allow retry after a confirmed payment failure
                parkingTicket.markPaymentFailed();
                return false;
            }
        } catch (RuntimeException ex) {
            parkingTicket.markPaymentFailed();
            return false;
        }

        // SECTION 3: Complete exit operation
        // release parking spot
        synchronized (this) {
            synchronized (parkingTicket) {
                parkingTicket.getParkingSpot().unparkVehicle();
                parkingTicket.closeTicket();
                activeTickets.remove(vehicleToExit.getRegistrationNo());
            }
        }

        return true;
    }

    public synchronized void addParkingFloor(ParkingFloor parkingFloor) {
        if (parkingFloor != null) {
            parkingFloors.add(parkingFloor);
        }
    }

    public synchronized void addEntryGate(EntryGate entryGate) {
        if (entryGate != null) {
            entryGates.add(entryGate);
        }
    }

    public synchronized void addExitGate(ExitGate exitGate) {
        if (exitGate != null) {
            exitGates.add(exitGate);
        }
    }
}

class ParkingTicket {
    private final String id;
    private final Vehicle vehicle;
    private final LocalDateTime entryTime;
    private final ParkingSpot parkingSpot;
    private TicketStatus status;
    private double parkingFee;

    public ParkingTicket(String id, Vehicle vehicle, ParkingSpot parkingSpot) {
        this.id = id;
        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.entryTime = LocalDateTime.now();
        this.status = TicketStatus.ACTIVE;
    }

    public synchronized boolean markPaymentPending() {
        if (status != TicketStatus.ACTIVE) {
            return false;
        }
        status = TicketStatus.PAYMENT_PENDING;
        return true;
    }

    public synchronized void markPaymentFailed() {
        if (status == TicketStatus.PAYMENT_PENDING) {
            status = TicketStatus.ACTIVE;
        }
    }

    public synchronized void closeTicket() {
        if (status == TicketStatus.PAYMENT_PENDING) {
            status = TicketStatus.CLOSED;
        }
    }

    public synchronized TicketStatus getStatus() {
        return status;
    }

    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
    }

    public double getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(double parkingFee) {
        this.parkingFee = parkingFee;
    }
}

public class ParkingLotProblem {
    // Driver Class
}
