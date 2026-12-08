package model;

public class Krs {
    private final String nim;
    private final String tahunAjaran;
    private final String semester;
    private final String kodeMatkul;
    private final String namaMatkul;
    private final int sks;
    private final String nidnDosen;

    private double nilaiTugas;
    private double nilaiUts;
    private double nilaiUas;
    private double nilaiAkhir;
    private double nilaiMutu;
    private double bobot;
    private String grade = "-";
    private boolean sudahDinilai;

    public Krs(String nim, String tahunAjaran, String semester, String kodeMatkul,
               String namaMatkul, int sks, String nidnDosen) {
        this.nim = nim;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.kodeMatkul = kodeMatkul;
        this.namaMatkul = namaMatkul;
        this.sks = sks;
        this.nidnDosen = nidnDosen;
    }

    public void isiNilai(double tugas, double uts, double uas) {
        nilaiTugas = tugas;
        nilaiUts = uts;
        nilaiUas = uas;
        nilaiAkhir = 0.5 * tugas + 0.25 * uts + 0.25 * uas;
        if (nilaiAkhir >= 85)      { grade = "A";  nilaiMutu = 4.0; }
        else if (nilaiAkhir >= 80) { grade = "A-"; nilaiMutu = 3.5; }
        else if (nilaiAkhir >= 70) { grade = "B";  nilaiMutu = 3.0; }
        else if (nilaiAkhir >= 65) { grade = "B-"; nilaiMutu = 2.5; }
        else if (nilaiAkhir >= 55) { grade = "C";  nilaiMutu = 2.0; }
        else if (nilaiAkhir >= 40) { grade = "D";  nilaiMutu = 1.0; }
        else                       { grade = "E";  nilaiMutu = 0.0; }
        bobot = sks * nilaiMutu;
        sudahDinilai = true;
    }

    public String getNim() { return nim; }
    public String getTahunAjaran() { return tahunAjaran; }
    public String getSemester() { return semester; }
    public String getPeriode() { return tahunAjaran + " " + semester; }
    public String getKodeMatkul() { return kodeMatkul; }
    public String getNamaMatkul() { return namaMatkul; }
    public int getSks() { return sks; }
    public String getNidnDosen() { return nidnDosen; }
    public double getNilaiTugas() { return nilaiTugas; }
    public double getNilaiUts() { return nilaiUts; }
    public double getNilaiUas() { return nilaiUas; }
    public double getNilaiAkhir() { return nilaiAkhir; }
    public double getNilaiMutu() { return nilaiMutu; }
    public double getBobot() { return bobot; }
    public String getGrade() { return grade; }
    public boolean isSudahDinilai() { return sudahDinilai; }

    public Krs copy() {
        Krs copy = new Krs(nim, tahunAjaran, semester, kodeMatkul, namaMatkul, sks, nidnDosen);
        if (sudahDinilai) {
            copy.isiNilai(nilaiTugas, nilaiUts, nilaiUas);
        }
        return copy;
    }
}
