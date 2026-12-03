package tema2.unicast.tcp.unicast.adivinaNumero;

public class SecretNumTCP {
    /* Classe que genera números aleatoris per jugar a endivinar-los i els comprova
     * amb el mètode comprova que retorna 0 si és encertat, 1 si és el número a buscar és més petit,
     * i 2 si el número buscat és més gran.
     */

    private int num;

    public SecretNumTCP() {
        num = 0;
    }

    public SecretNumTCP(int n) {
        pensa(n);
    }

    /**
     * Genera un número aleatori de 0 fins a max
     *
     * @param max
     */
    public void pensa(int max) {
        setNum((int) ((Math.random() * max) + 1));
        //System.out.println("He pensat el " + getNum());
    }

    /**
     *
     * @param n número a comprovar
     * @return 0 si és encertat, 1 si és el número a buscar és més petit,
     * i 2 si el número buscat és més gran
     */
    public int comprova(int n) {
        if (num == n) return 0;
        else if (num < n) return 1;
        else return 2;
    }

    public String comprova(String s) {
        int n = Integer.parseInt(s);
        if (num == n) return "Correcte";
        else if (num < n) return "Més petit";
        else return "Més gran";
    }

    public int getNum() {
        return num;
    }

    private void setNum(int num) {
        this.num = num;
    }


}