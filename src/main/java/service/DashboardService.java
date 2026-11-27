package service;

import model.DashboardData;
import repository.DashboardRepository;

public final class DashboardService {
    private final DashboardRepository repository = new DashboardRepository();

    public DashboardData load() {
        return repository.load();
    }
}
