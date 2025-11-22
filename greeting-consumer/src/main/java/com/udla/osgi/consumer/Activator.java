package com.udla.osgi.consumer;

import com.udla.osgi.api.GreetingService;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.util.tracker.ServiceTracker;

public class Activator implements BundleActivator {

    private volatile boolean isRunning = true;
    private ServiceTracker<GreetingService, GreetingService> tracker;

    @Override
    public void start(BundleContext context) {
        initializeServiceTracker(context);
        logServiceSearch();

        startServiceMonitorThread();
    }

    @Override
    public void stop(BundleContext context) {
        stopServiceMonitor();
        closeServiceTracker();
        logBundleStopped();
    }

    private void initializeServiceTracker(BundleContext context) {
        tracker = new ServiceTracker<>(context, GreetingService.class, null);
        tracker.open();
    }

    private void logServiceSearch() {
        System.out.println("--------[Consumer]----------");
        System.out.println("Buscando GREETINGSERVICE");
    }

    private void startServiceMonitorThread() {
        new Thread(() -> {
            while (isRunning) {
                checkGreetingService();
                sleep();
            }
        }).start();
    }

    private void checkGreetingService() {
        GreetingService service = tracker.getService();
        if (service != null) {
            System.out.println("[Consumer] " + service.greet("Nicolas"));
        } else {
            System.out.println("[Consumer] El servicio no está disponible (provider apagado)");
        }
    }

    private void stopServiceMonitor() {
        isRunning = false;
    }

    private void closeServiceTracker() {
        tracker.close();
    }

    private void logBundleStopped() {
        System.out.println("[Consumer] BUNDLE ha sido detenido");
    }

    private void sleep() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException ignored) {}
    }
}
