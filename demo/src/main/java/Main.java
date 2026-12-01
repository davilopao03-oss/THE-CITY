import java.sql.Connection;

import javax.swing.JFrame;

import conexao.Conexao;
import visao.TheMenu;

public class Main {
    public static void main(String[] args) {
        
        Connection con = Conexao.conectar();
        
        if (con != null) {
            //caso deu certo mesmo
        } else {
            System.out.println("Teve algum erro e o programador se deu mau na frente de todo mundo igual um idiota.");
        }

        JFrame janela = new JFrame("THE-CITY");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(1280, 720);
        janela.setLocationRelativeTo(null);
        janela.add(new TheMenu());
        janela.setVisible(true);
        
    }
}