package org.example;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class App {

    public static void main(String[] args) {
        // --- INITIALISIERUNG DER MANAGER ---
        ClientManager clientManager = new ClientManager();
        ChargingStationManager chargingStationManager = new ChargingStationManager();
        PricingManager pricingManager = new PricingManager();
        ChargingSessionManager sessionManager = new ChargingSessionManager(chargingStationManager, pricingManager);
        InvoiceManager invoiceManager = new InvoiceManager();


        // ---------------------------------------------------------
        // 1. CLIENTS ANLEGEN (5 Stück)
        // ---------------------------------------------------------
        System.out.println("=== 1. CREATING CLIENTS ===");

        List<Client> myClients = new ArrayList<>();

        // Client 1: Arian
        Client clientArian = clientManager.createAccount("Arian", "arian@sadeghian.com", "123");
        clientArian.setPrepaidBalance(100.0);
        myClients.add(clientArian);

        // 4 weitere Clients hinzufügen
        Client c2 = clientManager.createAccount("Ben", "ben@example.com", "pass");
        c2.setPrepaidBalance(50.0);
        myClients.add(c2);

        Client c3 = clientManager.createAccount("Clara", "clara@example.com", "pass");
        c3.setPrepaidBalance(150.0);
        myClients.add(c3);

        Client c4 = clientManager.createAccount("David", "david@example.com", "pass");
        c4.setPrepaidBalance(20.0);
        myClients.add(c4);

        Client c5 = clientManager.createAccount("Emma", "emma@example.com", "pass");
        c5.setPrepaidBalance(200.0);
        myClients.add(c5);

        System.out.println("Created " + myClients.size() + " Clients:");
        for (Client c : myClients) {
            System.out.println(" - User: " + c.getName() + " | Balance: " + c.getPrepaidBalance() + " EUR");
        }
        System.out.println();


        // ---------------------------------------------------------
        // 2. STATIONS & CHARGERS ANLEGEN (10 Locations)
        // ---------------------------------------------------------
        System.out.println("=== 2. CREATING STATIONS NETWORK ===");

        // Station 1: City Center (Unsere Demo-Station)
        ChargingStation demoStation = chargingStationManager.createStation("City Center", "Main Street 1, 1010 Vienna");
        // 3 Charger für City Center
        chargingStationManager.addChargerToStation(demoStation.getStationId(), "CC-AC-1", ChargerType.AC, 22.0);
        chargingStationManager.addChargerToStation(demoStation.getStationId(), "CC-DC-1", ChargerType.DC, 50.0);
        chargingStationManager.addChargerToStation(demoStation.getStationId(), "CC-DC-2", ChargerType.DC, 150.0);

        // 9 weitere Stationen generieren
        String[][] locations = {
                {"Airport", "Terminal Rd 1"},
                {"Shopping Mall", "Shop St 5"},
                {"University", "Knowledge Ave 10"},
                {"Tech Park", "Silicon Way 2"},
                {"Central Station", "Rail Rd 1"},
                {"Opera House", "Music Ln 9"},
                {"City Park", "Green Blvd 4"},
                {"Harbor", "Dockside 3"},
                {"Industrial Zone", "Factory Rd 88"}
        };

        for (String[] loc : locations) {
            String name = loc[0];
            String address = loc[1];
            ChargingStation s = chargingStationManager.createStation(name, address);

            // Einzigartiges Kürzel für IDs generieren (z.B. Airport -> AIR)
            String prefix = name.substring(0, 3).toUpperCase().replaceAll(" ", "");

            // Jeweils 3 Charger hinzufügen (1x AC, 2x DC)
            chargingStationManager.addChargerToStation(s.getStationId(), prefix + "-AC-1", ChargerType.AC, 11.0);
            chargingStationManager.addChargerToStation(s.getStationId(), prefix + "-DC-1", ChargerType.DC, 50.0);
            chargingStationManager.addChargerToStation(s.getStationId(), prefix + "-DC-2", ChargerType.DC, 150.0);
        }


        // ---------------------------------------------------------
        // 3. OUTPUT: NETZWERK-ÜBERSICHT (Limitiert auf 1)
        // ---------------------------------------------------------
        System.out.println("=== NETWORK OVERVIEW (First Station Only) ===");
        List<ChargingStation> allStations = chargingStationManager.getAllStations();

        // Counter initialisieren, um nur 1 Station auszugeben
        int printCount = 0;

        for (ChargingStation s : allStations) {
            if (printCount >= 1) {
                break; // Stop nach 1 Ausgabe
            }

            System.out.println("Station: " + s.getName() + " [" + s.getAddress() + "]");
            // Charger sortiert oder einfach iteriert ausgeben
            for (Charger c : s.getChargers().values()) {
                System.out.println("   -> Charger: " + c.getChargerId()
                        + " | Type: " + c.getType()
                        + " | Power: " + c.getPowerLevelKw() + "kW"
                        + " | Status: " + c.getStatus());
            }
            System.out.println("------------------------------------------------");
            printCount++;
        }
        System.out.println("... (List truncated. Showing " + printCount + " of " + allStations.size() + " stations)");
        System.out.println("Total Stations created: " + allStations.size());
        System.out.println();


        // ---------------------------------------------------------
        // 4. PRICING CONFIGURATION & SIMULATION
        // ---------------------------------------------------------

        // A) WICHTIG: Erstmal Standardpreis für ALLE Stationen setzen
        for (ChargingStation s : allStations) {
            pricingManager.updateAcDcPrices(s.getStationId(), ChargerType.AC, 0.50, 0.10);
        }

        // B) Daily Pricing 1: Rabatt für HEUTE nur am "City Center" (demoStation)
        DayOfWeek today = LocalDateTime.now().getDayOfWeek();
        pricingManager.updateDailyPrice(
                demoStation.getStationId(),
                ChargerType.AC,
                today,
                0.25, // Heute günstiger! (Standard war 0.50)
                0.05
        );

        // C) Daily Pricing 2: Simulation weiterer Tage (nur für City Center gesetzt)
        // Samstag ist teurer (High Demand)
        pricingManager.updateDailyPrice(
                demoStation.getStationId(),
                ChargerType.AC,
                DayOfWeek.SATURDAY,
                0.90,
                0.20
        );
        // Mittwoch ist noch billiger (Happy Hour)
        pricingManager.updateDailyPrice(
                demoStation.getStationId(),
                ChargerType.AC,
                DayOfWeek.WEDNESDAY,
                0.20,
                0.05
        );

        // --- SIMULATION OUTPUT ---
        System.out.println("=== PRICING CHECK & SIMULATION (City Center) ===");
        StationPricing pricing = pricingManager.getPricingForStation(demoStation.getStationId());

        // 1. Check Standard
        pricing.getEnergyPrice(ChargerType.AC).ifPresent(p ->
                System.out.println("Standard AC price: " + p.getPricePerKwh() + " €/kWh"));

        // 2. Check Heute
        pricing.getEffectivePrice(ChargerType.AC, LocalDateTime.now()).ifPresent(p ->
                System.out.println("Effective Price NOW (" + today + "): " + p.getPricePerKwh() + " €/kWh (Discount Active!)"));

        // 3. Check Simulation Samstag
        LocalDateTime simSaturday = getNextDay(DayOfWeek.SATURDAY);
        pricing.getEffectivePrice(ChargerType.AC, simSaturday).ifPresent(p -> {
            System.out.println("Simulated Price SATURDAY: " + p.getPricePerKwh() + " €/kWh (High Price!)");
        });

        // 4. Check Simulation Mittwoch
        LocalDateTime simWednesday = getNextDay(DayOfWeek.WEDNESDAY);
        pricing.getEffectivePrice(ChargerType.AC, simWednesday).ifPresent(p -> {
            System.out.println("Simulated Price WEDNESDAY: " + p.getPricePerKwh() + " €/kWh (Super Discount!)");
        });

        System.out.println();


        // ---------------------------------------------------------
        // 5. DEMO: 5 CLIENTS LADEN (Sessions & Invoices)
        // ---------------------------------------------------------

        System.out.println("=== 5. RUNNING CHARGING SESSIONS (5 Clients) ===");

        // Wir lassen jeden der 5 Clients an einer anderen Station laden
        for (int i = 0; i < myClients.size(); i++) {
            Client client = myClients.get(i);
            ChargingStation station = allStations.get(i); // Client 0 -> Station 0, Client 1 -> Station 1...

            // Wir suchen uns einen AC Charger an der Station
            Optional<Charger> chargerOpt = station.getChargers().values().stream()
                    .filter(c -> c.getType() == ChargerType.AC)
                    .findFirst();

            if (chargerOpt.isPresent()) {
                Charger charger = chargerOpt.get();
                System.out.println(">> Client " + client.getName() + " starts charging at " + station.getName() + "...");

                try {
                    // 1. Session starten
                    ChargingSession session = sessionManager.startSession(client, station.getStationId(), charger.getChargerId());

                    // 2. Verbrauch simulieren
                    double energy = 10.0 + (i * 2.0); // 10, 12, 14... kWh
                    int minutes = 30 + (i * 5);       // 30, 35, 40... Min

                    // 3. Stoppen
                    session = sessionManager.stopSession(session.getSessionId(), energy, minutes);

                    // 4. Abrechnung
                    Invoice inv = invoiceManager.createInvoice(session);
                    double amount = inv.getAmount();

                    client.deductFromPrepaidBalance(amount);

                    // 5. Output (JETZT MIT DURATION)
                    System.out.println("   [INVOICE] ID: " + inv.getInvoiceId()
                            + " | Duration: " + inv.getDurationMinutes() + " min"
                            + " | Cost: " + String.format("%.2f", amount) + " EUR"
                            + " | Rate: " + session.getPricePerKwhAtStart() + " €/kWh");

                } catch (Exception e) {
                    System.out.println("   ERROR: " + e.getMessage());
                }
            }
        }
        System.out.println();


        // ---------------------------------------------------------
        // 6. UPDATED BALANCES ANZEIGEN (NEU!)
        // ---------------------------------------------------------
        System.out.println("=== UPDATED CLIENT BALANCES ===");
        for (Client c : myClients) {
            System.out.println(" - User: " + c.getName()
                    + " | New Balance: " + String.format("%.2f", c.getPrepaidBalance()) + " EUR");
        }
        System.out.println();


        // ---------------------------------------------------------
        // 7. DASHBOARD & ENDE
        // ---------------------------------------------------------
        System.out.println("=== STATION STATUS DASHBOARD (Monitoring) ===");
        // Zeigt alle Stationen (Monitoring)
        List<ChargingSessionManager.StationStatusSummary> dashboard =
                sessionManager.getStationStatusDashboard();
        for (ChargingSessionManager.StationStatusSummary s : dashboard) {
            long occupied = s.chargerStatuses.stream().filter(st -> st.contains("OCCUPIED")).count();
            // Nur ausgeben, wenn Station relevant ist oder einfach kompakt
            System.out.println("Station " + s.name + " (" + s.stationId + ") | Occupied: " + occupied);
        }
        System.out.println();

        System.out.println("=== DEMO COMPLETE ===");
    }

    // Hilfsmethode für die Simulation
    private static LocalDateTime getNextDay(DayOfWeek targetDay) {
        LocalDateTime date = LocalDateTime.now();
        if (date.getDayOfWeek() == targetDay) {
            date = date.plusDays(7);
        } else {
            while (date.getDayOfWeek() != targetDay) {
                date = date.plusDays(1);
            }
        }
        return date;
    }
}