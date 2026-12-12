package repository;

import java.util.List;
import model.Periode;

public interface PeriodeRepository {
    List<Periode> findAllPeriode();
}
