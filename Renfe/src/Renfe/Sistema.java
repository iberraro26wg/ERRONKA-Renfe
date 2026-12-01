package Renfe;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;


public class Sistema {
    //ATRIBUTUAK
    public static final int MAX_GELTOKIAK = 20;
    public static final int MAX_IBILBIDEAK = 20;
    public static final int MAX_TRENAK = 20;
    public static final int MAX_BIDAIARIAK = 50;
    public static final int MAX_ERRESERBAK = 100;

    private Geltokia[] geltokiak = new Geltokia[MAX_GELTOKIAK];
    private Ibilbidea[] ibilbideak = new Ibilbidea[MAX_IBILBIDEAK];
    private Trena[] trenak = new Trena[MAX_TRENAK];
    private Bidaiaria[] bidaiariak = new Bidaiaria[MAX_BIDAIARIAK];
    private Erreserbak[] erreserbak = new Erreserbak[MAX_ERRESERBAK];
    private double[][] prezioak = new double[MAX_GELTOKIAK][MAX_GELTOKIAK];

    private int geltokiKop = 0;
    private int ibilbideKop = 0;
    private int trenKop = 0;
    private int bidaiariKop = 0;
    private int erreserbaKop = 0;
    private int hurrengoErreserbaId = 1;

    //ERAIKITZAILEAK
    public Sistema() {
        datuakHasieratu();
    }

    //GETTER
    public Geltokia[] getGeltokiak() { return geltokiak; }
    public Ibilbidea[] getIbilbideak() { return ibilbideak; }
    public Trena[] getTrenak() { return trenak; }
    public Bidaiaria[] getBidaiariak() { return bidaiariak; }
    public Erreserbak[] getErreserbak() { return erreserbak; }
    public int getGeltokiKop() { return geltokiKop; }
    public int getIbilbideKop() { return ibilbideKop; }
    public int getTrenKop() { return trenKop; }
    public int getBidaiariKop() { return bidaiariKop; }
    public int getErreserbaKop() { return erreserbaKop; }

    // =====================================================================
    // DATUAK HASIERATU (1. betekizuna: datu-egiturak)
    // =====================================================================
    private void datuakHasieratu() {
        // Geltokiak (id = posizioa array-an, 0tik hasita)
        String[] izenak = {
                "Irun", "Donostia", "Zarautz", "Tolosa", "Bilbo-Abando",
                "Gasteiz", "Iruñea", "Valladolid", "Zaragoza", "Bartzelona-Sants",
                "Madril-Atocha", "Sevilla-Santa Justa"
        };
        for (int i = 0; i < izenak.length; i++) {
            geltokiak[i] = new Geltokia(i, izenak[i]);
            geltokiKop++;
        }

        // Prezioak geltokien artean (EUR eserleku bakoitzeko)
        for (int i = 0; i < geltokiKop; i++) {
            for (int j = 0; j < geltokiKop; j++) {
                if (i == j) {
                    prezioak[i][j] = 0.0;
                } else {
                    prezioak[i][j] = Math.abs(i - j) * 4.5;
                }
            }
        }

        // Ibilbideak (geltoki-idak eta geltoki bakoitzaren arteko minutuak)
        Ibilbidea ib1 = ibilbideaSortu("Irun - Bilbo", new int[]{0, 1, 2, 4}, new int[]{20, 25, 65});
        Ibilbidea ib2 = ibilbideaSortu("Bilbo - Irun", new int[]{4, 2, 1, 0}, new int[]{65, 25, 20});
        Ibilbidea ib3 = ibilbideaSortu("Irun - Gasteiz", new int[]{0, 1, 3, 5}, new int[]{20, 25, 60});
        Ibilbidea ib4 = ibilbideaSortu("Irun - Madril", new int[]{0, 1, 5, 7, 10}, new int[]{20, 65, 110, 65});
        Ibilbidea ib5 = ibilbideaSortu("Bilbo - Bartzelona", new int[]{4, 5, 6, 8, 9}, new int[]{50, 55, 95, 100});

        // Trenak: ibilbide bakoitzeko bi egunetan, eta ordu gehigarriak
        Ibilbidea[] guztiak = {ib1, ib2, ib3, ib4, ib5};
        String[] egunak = {"2026-12-02", "2026-12-03"};
        for (int i = 0; i < guztiak.length; i++) {
            String ordua = String.format("%02d:00", 7 + i);
            for (int e = 0; e < egunak.length; e++) {
                trenaSortu(guztiak[i], egunak[e], ordua);
            }
        }
        Trena t1 = trenak[0];   // Irun - Bilbo, 2026-12-02 07:00
        Trena t2 = trenak[2];   // Bilbo - Irun, 2026-12-02 08:00
        trenaSortu(ib1, "2026-12-02", "15:00");
        trenaSortu(ib2, "2026-12-02", "16:00");
        Trena tZaharra = trenaSortu(ib3, "2026-11-20", "09:00");

        // Bidaiariak
        bidaiariaSortu("11111111A", "Ane", "Etxebarria", "ane", "1234");
        bidaiariaSortu("22222222B", "Jon", "Agirre", "jon", "1234");
        bidaiariaSortu("33333333C", "Maite", "Zubizarreta", "maite", "1234");
        bidaiariaSortu("44444444D", "Unai", "Mendizabal", "unai", "1234");
        bidaiariaSortu("55555555E", "Irati", "Garmendia", "irati", "1234");

        // Adibide-erreserbak
        erreserbaGorde(bidaiariak[0], t1, geltokiak[0], geltokiak[4], "2026-11-20 10:30",
                bidaiDataOsatu(t1, geltokiak[0]), new String[]{"1A", "1B"});
        erreserbaGorde(bidaiariak[1], t2, geltokiak[4], geltokiak[0], "2026-11-22 16:15",
                bidaiDataOsatu(t2, geltokiak[4]), new String[]{"1A"});
        erreserbaGorde(bidaiariak[2], tZaharra, geltokiak[0], geltokiak[5], "2026-11-10 12:00",
                bidaiDataOsatu(tZaharra, geltokiak[0]), new String[]{"3C", "3D"});
    }

    private Ibilbidea ibilbideaSortu(String izena, int[] geltokiIdak, int[] denborak) {
        Ibilbidea ib = new Ibilbidea(ibilbideKop + 1, izena);
        for (int i = 0; i < geltokiIdak.length; i++) {
            ib.geltokiaGehitu(geltokiak[geltokiIdak[i]], i == 0 ? 0 : denborak[i - 1]);
        }
        ibilbideak[ibilbideKop] = ib;
        ibilbideKop++;
        return ib;
    }

    private Trena trenaSortu(Ibilbidea ib, String data, String ordua) {
        Trena t = new Trena(trenKop + 1, ib, data, ordua);
        trenak[trenKop] = t;
        trenKop++;
        return t;
    }

    private void bidaiariaSortu(String nan, String izena, String abizenak, String erabiltzailea, String pasahitza) {
        bidaiariak[bidaiariKop] = new Bidaiaria(bidaiariKop + 1, nan, izena, abizenak, erabiltzailea, pasahitza);
        bidaiariKop++;
    }

    // =====================================================================
    // LAGUNTZAILEAK
    // =====================================================================

    // Zenbaki oso bat irakurtzen du; okerra bada berriro eskatzen du
    public static int zenbakiaIrakurri(Scanner sc) {
        while (true) {
            String lerroa = sc.nextLine().trim();
            try {
                return Integer.parseInt(lerroa);
            } catch (NumberFormatException e) {
                System.out.println("Zenbaki oso bat sartu behar duzu.");
            }
        }
    }

    private static String orain() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private static String prezioaFormatua(double prezioa) {
        return String.format(Locale.ROOT, "%.2f", prezioa);
    }

    private static int orduaMinututan(String ordua) {
        int orduak = Integer.parseInt(ordua.substring(0, 2));
        int minutuak = Integer.parseInt(ordua.substring(3, 5));
        return orduak * 60 + minutuak;
    }

    private static String minutuakOrdua(int minutuTotalak) {
        int orduak = (minutuTotalak / 60) % 24;
        int minutuak = minutuTotalak % 60;
        return String.format("%02d:%02d", orduak, minutuak);
    }

    // Trenak 'posizioa' posizioko geltokitik zer ordutan irteten den (minutuak)
    private static int geltokiOrduaMin(Trena t, int posizioa) {
        return orduaMinututan(t.getIrteeraOrdua()) + t.getIbilbidea().denbora(0, posizioa);
    }

    // Bidaiaren data eta ordua (irteera-geltokian): "2026-12-02 07:20"
    private String bidaiDataOsatu(Trena t, Geltokia irteera) {
        int pos = t.getIbilbidea().posizioa(irteera);
        return t.getIrteeraData() + " " + minutuakOrdua(geltokiOrduaMin(t, pos));
    }

    private boolean egindaDa(Erreserbak e) {
        return e.getBidaiData().compareTo(orain()) < 0;
    }

    private boolean dataZuzena(String data) {
        try {
            LocalDate.parse(data);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // "1A" -> {0, 0}; baliogabea bada null
    private int[] eserlekuaParseatu(String kodea) {
        String k = kodea.trim().toUpperCase();
        if (k.length() < 2 || k.length() > 4) return null;
        char letra = k.charAt(k.length() - 1);
        String zenbakia = k.substring(0, k.length() - 1);
        for (int i = 0; i < zenbakia.length(); i++) {
            if (!Character.isDigit(zenbakia.charAt(i))) return null;
        }
        int ilara = Integer.parseInt(zenbakia) - 1;
        int zutabea = letra - 'A';
        if (ilara < 0 || ilara >= Trena.ILARA_MAX || zutabea < 0 || zutabea >= Trena.ZUTABEAK) return null;
        return new int[]{ilara, zutabea};
    }

    private static String eserlekuEtiketa(int ilara, int zutabea) {
        return (ilara + 1) + "" + (char) ('A' + zutabea);
    }

    private void eserlekuakMarkatu(Trena t, String[] eserlekuak, boolean okupatuta) {
        for (int i = 0; i < eserlekuak.length; i++) {
            int[] p = eserlekuaParseatu(eserlekuak[i]);
            if (p != null) t.getEserlekuak()[p[0]][p[1]] = okupatuta;
        }
    }

    private Geltokia geltokiaBilatu(String testua) {
        String t = testua.trim();
        if (t.length() == 0) return null;
        boolean zenbakia = true;
        for (int i = 0; i < t.length(); i++) {
            if (!Character.isDigit(t.charAt(i))) zenbakia = false;
        }
        if (zenbakia) {
            int n = Integer.parseInt(t);
            if (n >= 1 && n <= geltokiKop) return geltokiak[n - 1];
            return null;
        }
        for (int i = 0; i < geltokiKop; i++) {
            if (geltokiak[i].getIzena().equalsIgnoreCase(t)) return geltokiak[i];
        }
        return null;
    }

    private void geltokiakErakutsi() {
        System.out.println("Geltokiak:");
        for (int i = 0; i < geltokiKop; i++) {
            System.out.println("  " + (i + 1) + ". " + geltokiak[i].getIzena());
        }
    }

    // Erreserba bat kodearen bidez bilatzen du ("ERR01", "err01" edo "1")
    public Erreserbak erreserbaBilatu(String kodea) {
        String k = kodea.trim().toUpperCase();
        for (int i = 0; i < erreserbaKop; i++) {
            if (erreserbak[i].getKodea().equals(k) || String.valueOf(erreserbak[i].getId_erreserba()).equals(k)) {
                return erreserbak[i];
            }
        }
        return null;
    }

    private void erreserbaInprimatu(Erreserbak e) {
        System.out.println("Kodea: " + e.getId_erreserba());
        System.out.println("Bidaiaria: " + e.getBidaiaria().getIzena() + " " + e.getBidaiaria().getAbizenak());
        System.out.println("Trena: " + e.getTrena().getId_trena() + " (" + e.getTrena().getIbilbidea().getIzena() + ")");
        System.out.println("Irteera: " + e.getIrteera().getIzena() + " -> Helmuga: " + e.getHelmuga().getIzena());
        System.out.println("Bidaiaren data: " + e.getBidaiData());
        System.out.println("Eserlekuak: " + e.eserlekuakTestua());
        System.out.println("Prezio totala: " + prezioaFormatua(e.getPrezioa()) + " EUR");
    }

    // Bidaiaria identifikatzen du (erabiltzailea + pasahitza). Okerra bada null.
    public Bidaiaria bidaiariaIdentifikatu(Scanner sc) {
        System.out.println("Erabiltzailea:");
        String erab = sc.nextLine().trim();
        System.out.println("Pasahitza:");
        String pasa = sc.nextLine();
        for (int i = 0; i < bidaiariKop; i++) {
            if (erab.equals(bidaiariak[i].getErabiltzailea()) && pasa.equals(bidaiariak[i].getPasahitza())) {
                return bidaiariak[i];
            }
        }
        System.out.println("Erabiltzailea edo pasahitza okerra.");
        return null;
    }

    // Erreserba berria gordetzen du eta eserlekuak okupatzen ditu
    private Erreserbak erreserbaGorde(Bidaiaria bidaiaria, Trena trena, Geltokia irteera, Geltokia helmuga,
                                      String erreserbaData, String bidaiData, String[] eserlekuak) {
        double prezioa = prezioak[irteera.getId_geltokia()][helmuga.getId_geltokia()] * eserlekuak.length;
        Erreserbak e = new Erreserbak(hurrengoErreserbaId, bidaiaria, trena, irteera, helmuga,
                erreserbaData, bidaiData, eserlekuak, prezioa);
        hurrengoErreserbaId++;
        erreserbak[erreserbaKop] = e;
        erreserbaKop++;
        eserlekuakMarkatu(trena, eserlekuak, true);
        return e;
    }

    // =====================================================================
    // 2. ETA 3. BETEKIZUNA: TRENA BILATU (1. taldea)
    // =====================================================================

    // Irteera -> helmuga egin eta data horretan dauden trenak
    private Trena[] trenakBilatu(Geltokia irteera, Geltokia helmuga, String data) {
        Trena[] emaitzak = new Trena[MAX_TRENAK];
        int kop = 0;
        for (int i = 0; i < trenKop; i++) {
            Trena t = trenak[i];
            int a = t.getIbilbidea().posizioa(irteera);
            int b = t.getIbilbidea().posizioa(helmuga);
            if (a >= 0 && b > a && t.getIrteeraData().equals(data)) {
                emaitzak[kop] = t;
                kop++;
            }
        }
        return emaitzak;
    }

    private int trenZerrendaInprimatu(Trena[] emaitzak, Geltokia irteera, Geltokia helmuga) {
        int kop = 0;
        for (int i = 0; i < emaitzak.length && emaitzak[i] != null; i++) {
            Trena t = emaitzak[i];
            Ibilbidea ib = t.getIbilbidea();
            int a = ib.posizioa(irteera);
            int b = ib.posizioa(helmuga);
            int irteeraMin = geltokiOrduaMin(t, a);
            int iritsieraMin = geltokiOrduaMin(t, b);
            double prezioa = prezioak[irteera.getId_geltokia()][helmuga.getId_geltokia()];
            System.out.println((i + 1) + ". Trena " + t.getId_trena() + " | " + ib.getIzena()
                    + " | Irteera: " + minutuakOrdua(irteeraMin)
                    + " | Iritsiera: " + minutuakOrdua(iritsieraMin)
                    + " | Iraupena: " + (iritsieraMin - irteeraMin) + " min"
                    + " | Prezioa: " + prezioaFormatua(prezioa) + " EUR/eserlekua"
                    + " | Eserleku libreak: " + t.eserlekuLibreKop());
            kop++;
        }
        return kop;
    }

    public void trenaBilatu(Scanner sc) {
        System.out.println("\n--- TRENA BILATU ---");
        geltokiakErakutsi();
        System.out.println("Irteera-geltokia (zenbakia edo izena):");
        Geltokia irteera = geltokiaBilatu(sc.nextLine());
        System.out.println("Helmuga-geltokia (zenbakia edo izena):");
        Geltokia helmuga = geltokiaBilatu(sc.nextLine());
        if (irteera == null || helmuga == null) {
            System.out.println("Errorea: geltoki bat edo biak ez dira existitzen.");
            return;
        }
        if (irteera == helmuga) {
            System.out.println("Irteera eta helmuga ezin dira berdinak izan.");
            return;
        }
        System.out.println("Data (YYYY-MM-DD):");
        String data = sc.nextLine().trim();
        if (!dataZuzena(data)) {
            System.out.println("Data-formatua ez da zuzena.");
            return;
        }
        Trena[] emaitzak = trenakBilatu(irteera, helmuga, data);
        if (trenZerrendaInprimatu(emaitzak, irteera, helmuga) == 0) {
            System.out.println("Ez da trenik aurkitu ibilbide eta data horretarako.");
        }
    }

    // =====================================================================
    // 4. BETEKIZUNA: BILETEA EROSI (3. taldea)
    // =====================================================================

    // Bilatu -> trena aukeratu -> eserlekuak esleitu
    public void bileteaErosi(Scanner sc) {
        Bidaiaria bidaiaria = bidaiariaIdentifikatu(sc);
        if (bidaiaria == null) return;

        System.out.println("\n--- BILETEA EROSI ---");
        geltokiakErakutsi();
        System.out.println("Irteera-geltokia (zenbakia edo izena):");
        Geltokia irteera = geltokiaBilatu(sc.nextLine());
        System.out.println("Helmuga-geltokia (zenbakia edo izena):");
        Geltokia helmuga = geltokiaBilatu(sc.nextLine());
        if (irteera == null || helmuga == null) {
            System.out.println("Errorea: geltoki bat edo biak ez dira existitzen.");
            return;
        }
        if (irteera == helmuga) {
            System.out.println("Irteera eta helmuga ezin dira berdinak izan.");
            return;
        }
        System.out.println("Bidaiaren data (YYYY-MM-DD):");
        String data = sc.nextLine().trim();
        if (!dataZuzena(data)) {
            System.out.println("Data-formatua ez da zuzena.");
            return;
        }
        Trena[] emaitzak = trenakBilatu(irteera, helmuga, data);
        if (trenZerrendaInprimatu(emaitzak, irteera, helmuga) == 0) {
            System.out.println("Ez da trenik aurkitu ibilbide eta data horretarako.");
            return;
        }
        System.out.println("Aukeratu trenaren zenbakia (0 ezeztatzeko):");
        int aukera = zenbakiaIrakurri(sc);
        if (aukera < 1 || aukera > MAX_TRENAK || emaitzak[aukera - 1] == null) {
            System.out.println("Erosketa bertan behera utzi da.");
            return;
        }
        Trena trena = emaitzak[aukera - 1];
        bileteaErosi(sc, bidaiaria, trena, irteera, helmuga, bidaiDataOsatu(trena, irteera), orain());
    }

    public void bileteaErosi(Scanner sc, Bidaiaria bidaiaria, Trena trena, Geltokia irteera, Geltokia helmuga,
                             String bidaiData, String gaurkoData) {
        // Eserleku kopurua
        System.out.println("Zenbat eserleku?");
        int kop = zenbakiaIrakurri(sc);
        if (kop < 1 || kop > Trena.ILARA_MAX * Trena.ZUTABEAK) {
            System.out.println("Eserleku kopurua okerra.");
            return;
        }

        // Eserlekuak esleitu: lehenengo ilara berean jarraian, bestela libreak ordenan
        boolean[][] eserlekuak = trena.getEserlekuak();
        int[][] hautatuak = new int[kop][2];
        boolean aurkitua = false;
        for (int i = 0; i < Trena.ILARA_MAX && !aurkitua; i++) {
            int jarraian = 0;
            for (int j = 0; j < Trena.ZUTABEAK && !aurkitua; j++) {
                if (!eserlekuak[i][j]) {
                    jarraian++;
                    if (jarraian == kop) {
                        aurkitua = true;
                        for (int k = 0; k < kop; k++) {
                            hautatuak[k][0] = i;
                            hautatuak[k][1] = j - kop + 1 + k;
                        }
                    }
                } else {
                    jarraian = 0;
                }
            }
        }
        if (!aurkitua) {
            int n = 0;
            for (int i = 0; i < Trena.ILARA_MAX && n < kop; i++) {
                for (int j = 0; j < Trena.ZUTABEAK && n < kop; j++) {
                    if (!eserlekuak[i][j]) {
                        hautatuak[n][0] = i;
                        hautatuak[n][1] = j;
                        n++;
                    }
                }
            }
            aurkitua = (n == kop);
        }
        if (!aurkitua) {
            System.out.println("Ez dago hainbeste eserleku libre.");
            return;
        }

        // Erreserba gorde
        if (erreserbaKop >= MAX_ERRESERBAK) {
            System.out.println("Ezin da erreserba gehiago gorde.");
            return;
        }
        String[] etiketak = new String[kop];
        for (int i = 0; i < kop; i++) {
            etiketak[i] = eserlekuEtiketa(hautatuak[i][0], hautatuak[i][1]);
        }
        Erreserbak e = erreserbaGorde(bidaiaria, trena, irteera, helmuga, gaurkoData, bidaiData, etiketak);

        System.out.println("Erreserba eginda. Kodea: " + e.getKodea());
        System.out.println("Eserlekuak: " + e.eserlekuakTestua());
        System.out.println("Prezioa: " + prezioaFormatua(e.getPrezioa()) + " EUR");
    }

    // =====================================================================
    // 5. BETEKIZUNA: ERRESERBAK KONTSULTATU (5. taldea)
    // =====================================================================
    public void erreserbakKontsultatu(Scanner sc) {
        Bidaiaria bidaiaria = bidaiariaIdentifikatu(sc);
        if (bidaiaria == null) return;

        int kopurua = 0;
        for (int i = 0; i < erreserbaKop; i++) {
            if (erreserbak[i].getBidaiaria() == bidaiaria) kopurua++;
        }
        if (kopurua == 0) {
            System.out.println("Bidaiari honek ez du erreserbarik.");
            return;
        }

        int egindakoKopurua = 0;
        double guztiraGastatua = 0;

        System.out.println("\nOraindik egiteke dauden bidaiak:");
        boolean badagoEgiteke = false;
        for (int i = 0; i < erreserbaKop; i++) {
            if (erreserbak[i].getBidaiaria() == bidaiaria && !egindaDa(erreserbak[i])) {
                datuakInprimatu(erreserbak[i]);
                badagoEgiteke = true;
            }
        }
        if (!badagoEgiteke) {
            System.out.println("Ez dago egiteke dagoen bidaiarik.");
        }

        System.out.println("\nDagoeneko egindako bidaiak:");
        boolean badagoEginda = false;
        for (int i = 0; i < erreserbaKop; i++) {
            if (erreserbak[i].getBidaiaria() == bidaiaria && egindaDa(erreserbak[i])) {
                datuakInprimatu(erreserbak[i]);
                egindakoKopurua++;
                guztiraGastatua += erreserbak[i].getPrezioa();
                badagoEginda = true;
            }
        }
        if (!badagoEginda) {
            System.out.println("Ez dago egindako bidaiarik.");
        }

        System.out.println("\nEgindako bidaia kopurua: " + egindakoKopurua);
        System.out.println("Guztira gastatutako dirua: " + prezioaFormatua(guztiraGastatua) + " EUR");
    }

    private void datuakInprimatu(Erreserbak e) {
        Trena t = e.getTrena();
        Ibilbidea ib = t.getIbilbidea();
        int a = ib.posizioa(e.getIrteera());
        int b = ib.posizioa(e.getHelmuga());
        int irteeraMin = geltokiOrduaMin(t, a);
        int iritsieraMin = geltokiOrduaMin(t, b);

        System.out.println("Kodea: " + e.getKodea() + " - Trena: " + t.getId_trena());
        System.out.println("Erreserba eguna: " + e.getErreserbaData());
        System.out.println("Bidaia eguna: " + t.getIrteeraData());
        System.out.println("Irteera: " + e.getIrteera().getIzena() + " (" + minutuakOrdua(irteeraMin) + ")");
        System.out.println("Helmuga: " + e.getHelmuga().getIzena() + " (" + minutuakOrdua(iritsieraMin) + ")");
        System.out.println("Iraupena: " + (iritsieraMin - irteeraMin) + " min");
        System.out.println("Eserlekuak: " + e.eserlekuakTestua());
        System.out.println("Prezioa: " + prezioaFormatua(e.getPrezioa()) + " EUR");
        System.out.println();
    }

    // =====================================================================
    // 6. BETEKIZUNA: ERRESERBA ALDATU (4. taldea): data, ordua, eserlekuak
    // =====================================================================
    public void erreserbaAldatu(Scanner sc) {
        System.out.print("Sartu aldatu nahi duzun erreserbaren kodea (adib. ERR01): ");
        Erreserbak erreserba = erreserbaBilatu(sc.nextLine());
        if (erreserba == null) {
            System.out.println("Ez da kode hori duen erreserbarik aurkitu.");
            return;
        }

        System.out.println("\n--- ERRESERBAREN INFORMAZIOA ---");
        erreserbaInprimatu(erreserba);
        System.out.println("--------------------------------");

        System.out.println("Zer aldatu nahi duzu?");
        System.out.println("1. Data");
        System.out.println("2. Ordua");
        System.out.println("3. Eserlekuak");
        System.out.print("Aukeratu (1-3): ");
        int aukera = zenbakiaIrakurri(sc);

        switch (aukera) {
            case 1:
                dataAldatu(sc, erreserba);
                break;
            case 2:
                orduaAldatu(sc, erreserba);
                break;
            case 3:
                eserlekuakAldatu(sc, erreserba);
                break;
            default:
                System.out.println("Aukera okerra.");
                break;
        }
    }

    // Beste egun bateko tren bera (ibilbide bera)
    private void dataAldatu(Scanner sc, Erreserbak erreserba) {
        int behar = erreserba.getEserlekuak().length;
        Ibilbidea ib = erreserba.getTrena().getIbilbidea();
        String unekoData = erreserba.getTrena().getIrteeraData();

        System.out.println("\nBeste egun batzuetan eskuragarri dauden trenak ("
                + erreserba.getIrteera().getIzena() + " -> " + erreserba.getHelmuga().getIzena() + "):");
        Trena[] aukerak = new Trena[MAX_TRENAK];
        int aukeraKop = 0;
        for (int i = 0; i < trenKop; i++) {
            Trena t = trenak[i];
            if (t.getIbilbidea() == ib && !t.getIrteeraData().equals(unekoData) && t.eserlekuLibreKop() >= behar) {
                aukerak[aukeraKop] = t;
                aukeraKop++;
                System.out.println(aukeraKop + ". Data: " + t.getIrteeraData() + " | Ordua: "
                        + minutuakOrdua(geltokiOrduaMin(t, ib.posizioa(erreserba.getIrteera())))
                        + " (Libreak: " + t.eserlekuLibreKop() + ")");
            }
        }
        if (aukeraKop == 0) {
            System.out.println("Ez dago beste egunik libre ibilbide horretarako.");
            return;
        }
        trenaAldatuAukeratu(sc, erreserba, aukerak, aukeraKop, "Data");
    }

    // Egun bereko beste ordu bateko trena (ibilbide bera)
    private void orduaAldatu(Scanner sc, Erreserbak erreserba) {
        int behar = erreserba.getEserlekuak().length;
        Ibilbidea ib = erreserba.getTrena().getIbilbidea();
        String unekoData = erreserba.getTrena().getIrteeraData();

        System.out.println("\nEgun bereko (" + unekoData + ") beste ordu batzuetako trenak:");
        Trena[] aukerak = new Trena[MAX_TRENAK];
        int aukeraKop = 0;
        for (int i = 0; i < trenKop; i++) {
            Trena t = trenak[i];
            if (t.getIbilbidea() == ib && t.getIrteeraData().equals(unekoData) && t != erreserba.getTrena()
                    && t.eserlekuLibreKop() >= behar) {
                aukerak[aukeraKop] = t;
                aukeraKop++;
                System.out.println(aukeraKop + ". Ordua: "
                        + minutuakOrdua(geltokiOrduaMin(t, ib.posizioa(erreserba.getIrteera())))
                        + " (Libreak: " + t.eserlekuLibreKop() + ")");
            }
        }
        if (aukeraKop == 0) {
            System.out.println("Ez dago beste ordurik libre egun horretan.");
            return;
        }
        trenaAldatuAukeratu(sc, erreserba, aukerak, aukeraKop, "Ordua");
    }

    private void trenaAldatuAukeratu(Scanner sc, Erreserbak erreserba, Trena[] aukerak, int aukeraKop, String zer) {
        System.out.print("Aukeratu tren berriaren zenbakia (0 ezeztatzeko): ");
        int hautatua = zenbakiaIrakurri(sc);
        if (hautatua >= 1 && hautatua <= aukeraKop) {
            aldatuTrenaErreserban(erreserba, aukerak[hautatua - 1]);
            System.out.println(zer + " ondo aldatu da! Bidaia berria: " + erreserba.getBidaiData());
        } else {
            System.out.println("Aldaketa bertan behera utzi da.");
        }
    }

    // Eserlekuak tren zaharrean askatu eta berrian esleitu (ahal bada, eserleku berberak)
    private void aldatuTrenaErreserban(Erreserbak erreserba, Trena trenBerria) {
        String[] zaharrak = erreserba.getEserlekuak();
        eserlekuakMarkatu(erreserba.getTrena(), zaharrak, false);

        boolean[][] okupatuta = trenBerria.getEserlekuak();
        String[] berriak = new String[zaharrak.length];
        int esleituta = 0;

        // 1) eserleku berberak, libre badaude
        for (int i = 0; i < zaharrak.length; i++) {
            int[] p = eserlekuaParseatu(zaharrak[i]);
            if (p != null && !okupatuta[p[0]][p[1]]) {
                okupatuta[p[0]][p[1]] = true;
                berriak[i] = zaharrak[i];
                esleituta++;
            }
        }
        // 2) gainerakoak, lehen libreak
        for (int i = 0; i < Trena.ILARA_MAX && esleituta < zaharrak.length; i++) {
            for (int j = 0; j < Trena.ZUTABEAK && esleituta < zaharrak.length; j++) {
                if (!okupatuta[i][j]) {
                    for (int k = 0; k < berriak.length; k++) {
                        if (berriak[k] == null) {
                            okupatuta[i][j] = true;
                            berriak[k] = eserlekuEtiketa(i, j);
                            esleituta++;
                            break;
                        }
                    }
                }
            }
        }

        erreserba.setTrena(trenBerria);
        erreserba.setBidaiData(bidaiDataOsatu(trenBerria, erreserba.getIrteera()));
        erreserba.setEserlekuak(berriak);
        System.out.println("Esleitutako eserleku berriak: " + erreserba.eserlekuakTestua());
    }

    // Eserlekuak eskuz aldatu (+%5 aldatutako eserleku bakoitzeko)
    private void eserlekuakAldatu(Scanner sc, Erreserbak erreserba) {
        String[] uneko = erreserba.getEserlekuak();
        Trena trena = erreserba.getTrena();
        boolean[][] okupatuta = trena.getEserlekuak();

        System.out.println("Uneko eserlekuak: " + erreserba.eserlekuakTestua());
        System.out.println("Uneko prezioa: " + prezioaFormatua(erreserba.getPrezioa()) + " EUR");
        System.out.print("Eserlekuak eskuz aldatu nahi dituzu? (+%5 aldatutako eserleku bakoitzeko) (bai/ez): ");
        String erantzuna = sc.nextLine().trim();
        if (!erantzuna.equalsIgnoreCase("bai")) {
            System.out.println("Ez da aldaketarik egin.");
            return;
        }

        // Lehen 10 ilarak erakutsi (XX = okupatuta)
        System.out.println("\nTreneko eserlekuak (1-10 ilarak; trenak " + Trena.ILARA_MAX + " ilara ditu):");
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < Trena.ZUTABEAK; j++) {
                String kodea = eserlekuEtiketa(i, j);
                System.out.print(okupatuta[i][j] ? "[ XX ] " : String.format("[%-4s] ", kodea));
                if (j == 1) System.out.print("  ");
            }
            System.out.println();
        }

        String[] berriak = new String[uneko.length];
        int aldatutakoak = 0;
        for (int i = 0; i < uneko.length; i++) {
            boolean ondo = false;
            while (!ondo) {
                System.out.print("Sartu " + (i + 1) + ". eserleku berria (adib. 1C): ");
                String kodea = sc.nextLine().trim().toUpperCase();
                int[] p = eserlekuaParseatu(kodea);
                if (p == null) {
                    System.out.println("Eserleku hori ez da existitzen (ilarak: 1-" + Trena.ILARA_MAX + ", letrak: A-D).");
                    continue;
                }
                boolean errepikatuta = false;
                for (int k = 0; k < i; k++) {
                    if (berriak[k].equals(kodea)) errepikatuta = true;
                }
                boolean nirea = false;
                for (int k = 0; k < uneko.length; k++) {
                    if (uneko[k].equalsIgnoreCase(kodea)) nirea = true;
                }
                if (errepikatuta) {
                    System.out.println("Eserleku hori dagoeneko aukeratu duzu.");
                } else if (!okupatuta[p[0]][p[1]] || nirea) {
                    berriak[i] = kodea;
                    ondo = true;
                    if (!nirea) aldatutakoak++;
                } else {
                    System.out.println("Eserleku hori okupatuta dago.");
                }
            }
        }

        // Zaharrak askatu eta berriak okupatu
        eserlekuakMarkatu(trena, uneko, false);
        eserlekuakMarkatu(trena, berriak, true);

        double biletePrezioa = erreserba.getPrezioa() / uneko.length;
        double prezioBerria = erreserba.getPrezioa() + (aldatutakoak * biletePrezioa * 0.05);
        erreserba.setEserlekuak(berriak);
        erreserba.setPrezioa(prezioBerria);

        System.out.println("Eserlekuak aldatuta: " + erreserba.eserlekuakTestua());
        System.out.println("Prezio berria: " + prezioaFormatua(prezioBerria) + " EUR");
    }

    // =====================================================================
    // 7. BETEKIZUNA: ERRESERBA EZABATU (7. taldea)
    // =====================================================================
    public void erreserbaEzabatu(Scanner sc) {
        System.out.println("Sartu ezabatu nahi duzun erreserbaren kodea: ");
        String kodea = sc.nextLine();
        Erreserbak erreserba = erreserbaBilatu(kodea);
        if (erreserba == null) {
            System.out.println("Errorea: Ez da aurkitu '" + kodea.trim() + "' kodea duen erreserbarik.");
            return;
        }
        System.out.println("\n--- Aurkitutako erreserbaren informazioa ---");
        erreserbaInprimatu(erreserba);
        System.out.println("-------------------------------------------");
        System.out.print("Ziur zaude erreserba hau ezabatu nahi duzula? (B/E): ");
        String erantzuna = sc.nextLine().trim();
        while (!erantzuna.equalsIgnoreCase("E") && !erantzuna.equalsIgnoreCase("B")) {
            System.out.println("Sartutako erantzuna ez da baliozkoa, saiatu berriro (B/E):");
            erantzuna = sc.nextLine().trim();
        }
        if (erantzuna.equalsIgnoreCase("B")) {
            ezabatuErreserba(erreserba);
            System.out.println("Erreserba behar bezala ezabatu da.\n");
        } else {
            System.out.println("Ezabaketa bertan behera utzi da. Erreserba ez da ezabatu.");
        }
    }

    private void ezabatuErreserba(Erreserbak erreserba) {
        int pos = -1;
        for (int i = 0; i < erreserbaKop; i++) {
            if (erreserbak[i] == erreserba) {
                pos = i;
                break;
            }
        }
        if (pos == -1) return;

        // Eserlekuak askatu
        eserlekuakMarkatu(erreserba.getTrena(), erreserba.getEserlekuak(), false);

        // Array-a bete: gainerakoak ezkerrera mugitu
        for (int i = pos; i < erreserbaKop - 1; i++) {
            erreserbak[i] = erreserbak[i + 1];
        }
        erreserbak[erreserbaKop - 1] = null;
        erreserbaKop--;
    }
}
