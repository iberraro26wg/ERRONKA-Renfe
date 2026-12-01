package Renfe;
public class Trena {
    //ATRIBUTUAK
    public static final int ILARA_MAX = 100;
    public static final int ZUTABEAK = 4;
    private int id_trena;
    private Ibilbidea ibilbidea;
    private String irteeraData;      // YYYY-MM-DD
    private String irteeraOrdua;     // HH:MM (ibilbidearen lehen geltokitik)
    private boolean[][] eserlekuak;  // true = okupatuta

    //ERAIKITZAILEAK
    public Trena(int id_trena, Ibilbidea ibilbidea, String irteeraOrdua) {
        this(id_trena, ibilbidea, "", irteeraOrdua);
    }

    public Trena(int id_trena, Ibilbidea ibilbidea, String irteeraData, String irteeraOrdua) {
        this.id_trena = id_trena;
        this.ibilbidea = ibilbidea;
        this.irteeraData = irteeraData;
        this.irteeraOrdua = irteeraOrdua;
        this.eserlekuak = new boolean[ILARA_MAX][ZUTABEAK];
    }

    //GETTER
    public int getId_trena() { return id_trena; }
    public Ibilbidea getIbilbidea() { return ibilbidea; }
    public String getIrteeraData() { return irteeraData; }
    public String getIrteeraOrdua() { return irteeraOrdua; }
    public boolean[][] getEserlekuak() { return eserlekuak; }

    //SETTER
    public void setId_trena(int id_trena) { this.id_trena = id_trena; }
    public void setIbilbidea(Ibilbidea ibilbidea) { this.ibilbidea = ibilbidea; }
    public void setIrteeraData(String irteeraData) { this.irteeraData = irteeraData; }
    public void setIrteeraOrdua(String irteeraOrdua) { this.irteeraOrdua = irteeraOrdua; }

    //METODOAK
    public int eserlekuLibreKop() {
        int kop = 0;
        for (int i = 0; i < ILARA_MAX; i++) {
            for (int j = 0; j < ZUTABEAK; j++) {
                if (!eserlekuak[i][j]) kop++;
            }
        }
        return kop;
    }

    public static void FillTrain(String[] seats) {
        int SeatRow = 1;
        for (int i = 0; i < seats.length; i++) {
            if (i % 4 == 0) {
                seats[i] = SeatRow + "A";
                seats[i + 1] = SeatRow + "B";
                seats[i + 2] = SeatRow + "C";
                seats[i + 3] = SeatRow + "D";
                SeatRow++;
            }
        }
    }


    public static void DisplayTrain(String[] seats) {
        for (int i = 0; i < seats.length; i++) {
            if (i % 4 == 0 && i < 396) {
                System.out.println();
                System.out.print(seats[i] + "\t\t");
            } else if (i % 4 != 0 && i < 396) {
                System.out.print(seats[i] + "\t\t");
            }
            if (i >= 396 && i % 4 == 0) {
                System.out.println();
                System.out.print(seats[i] + "\t");
            }
            if (i > 396 && i % 4 != 0) {
                System.out.print(seats[i] + "\t");
            }
        }
        System.out.println();
    }
}
