package repository;

import java.util.List;
import model.Periode;
import model.Prodi;

public interface AcademicRepository {
    List<String> findAllFakultas();

    List<Prodi> findProdiByFakultas(String fakultas);

    List<Periode> findAllPeriode();
}
