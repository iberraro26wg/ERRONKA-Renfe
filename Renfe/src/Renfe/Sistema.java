package Renfe;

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

    //ERAIKITZAILEAK
    public Sistema() { }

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

   //Metodoak
   public void bileteaErosi(Scanner sc, Bidaiaria bidaiaria, Trena trena, Geltokia irteera, Geltokia helmuga,
                            String bidaiData, String gaurkoData) {
       // Bidaiaria identifikatu
       System.out.println("Erabiltzailea:");
       String erab = sc.nextLine();
       System.out.println("Pasahitza:");
       String pasa = sc.nextLine();
       if (!erab.equals(bidaiaria.getErabiltzailea()) || !pasa.equals(bidaiaria.getPasahitza())) {
           System.out.println("Erabiltzailea edo pasahitza okerra.");
           return;
       }

       // Eserleku kopurua
       System.out.println("Zenbat eserleku?");
       int kop = sc.nextInt();
       sc.nextLine();
       if (kop < 1) {
           System.out.println("Eserleku kopurua okerra.");
           return;
       }

       // Eserlekuak esleitu: lehenengo ilara berean jarraian, bestela libreak ordenan
       boolean[][] eserlekuak = trena.getEserlekuak();
       int[][] hautatuak = new int[kop][2];
       boolean aurkitua = false;
       for (int i = 0; i < 100 && !aurkitua; i++) {
           int jarraian = 0;
           for (int j = 0; j < 4 && !aurkitua; j++) {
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
           for (int i = 0; i < 100 && n < kop; i++) {
               for (int j = 0; j < 4 && n < kop; j++) {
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
       String emaitza = "";
       for (int i = 0; i < kop; i++) {
           etiketak[i] = (hautatuak[i][0] + 1) + "" + (char) ('A' + hautatuak[i][1]);
           emaitza = emaitza + etiketak[i];
           if (i < kop - 1) emaitza = emaitza + ", ";
       }
       erreserbak[erreserbaKop] = new Erreserbak(erreserbaKop + 1, bidaiaria, trena, irteera, helmuga, gaurkoData, bidaiData, etiketak);
       erreserbaKop++;

       // Eserlekuak okupatu
       for (int i = 0; i < kop; i++) {
           eserlekuak[hautatuak[i][0]][hautatuak[i][1]] = true;
       }

       System.out.println("Erreserba eginda. Kodea: " + erreserbaKop);
       System.out.println("Eserlekuak: " + emaitza);
       System.out.println("Prezioa: " + prezioak[irteera.getId_geltokia()][helmuga.getId_geltokia()] * kop + " EUR");
   }
}


