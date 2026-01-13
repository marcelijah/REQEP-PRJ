package stepDefinitions;

import org.example.*;
import java.util.List;

public class SharedContext {
    private static SharedContext instance;

    // Managers
    public final ChargingStationManager chargingStationManager;
    public final PricingManager pricingManager;
    public final ChargingSessionManager sessionManager;
    public final InvoiceManager invoiceManager;
    public final ClientManager clientManager;

    // Shared State Variables (aus den alten StepDefs zusammengeführt)
    public ChargingStation lastStation;
    public Charger lastCharger;
    public Client testClient;
    public ChargingSession lastSession;
    public Invoice lastInvoice;

    public Exception lastException;
    public Exception lastLocationException;

    public int previousStationVersion;
    public List<ChargingStationManager.StationSearchResult> lastSearchResults;
    public List<ChargingSessionManager.StationStatusSummary> lastStatusDashboard;
    public List<ChargingSessionManager.StationWorkload> lastWorkload;

    // Client Management specific
    public Client lastCreatedClient;
    public boolean lastLoginResult;
    public String tempName;
    public String tempEmail;
    public String tempPassword;
    public String emailForUpdate;
    public String emailForDeletion;

    private SharedContext() {
        chargingStationManager = new ChargingStationManager();
        pricingManager = new PricingManager();
        sessionManager = new ChargingSessionManager(chargingStationManager, pricingManager);
        invoiceManager = new InvoiceManager();
        clientManager = new ClientManager();
    }

    public static synchronized SharedContext getInstance() {
        if (instance == null) {
            instance = new SharedContext();
        }
        return instance;
    }

    public static synchronized void reset() {
        instance = new SharedContext();
    }
}