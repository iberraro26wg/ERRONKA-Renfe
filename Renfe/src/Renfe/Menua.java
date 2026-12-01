import Renfe.Sistema;
import java.util.Scanner;

void main(String[] args) {
    Scanner sc = new Scanner(System.in);
    Sistema sistema = new Sistema();

    int aukera = 0;
    while (aukera != 6) {
        menuaErakutsi();
        aukera = Sistema.zenbakiaIrakurri(sc);
        switch (aukera) {
            case 1:
                sistema.trenaBilatu(sc);
                break;
            case 2:
                sistema.bileteaErosi(sc);
                break;
            case 3:
                sistema.erreserbakKontsultatu(sc);
                break;
            case 4:
                sistema.erreserbaAldatu(sc);
                break;
            case 5:
                sistema.erreserbaEzabatu(sc);
                break;
            case 6:
                System.out.println("Ateratzen...");
                break;
            default:
                System.out.println("Aukera ez da egokia.");
        }
    }
    sc.close();
}

void menuaErakutsi() {
    System.out.println("\nAukeratu betekizuna: ");
    System.out.println("1. Trena bilatu");
    System.out.println("2. Biletea erosi");
    System.out.println("3. Erreserba kontsultatu");
    System.out.println("4. Erreserba aldatu ");
    System.out.println("5. Erreserba ezabatu");
    System.out.println("6. Irten");
}

