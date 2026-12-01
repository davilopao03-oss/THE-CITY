package controle;

import dao.SaveGameDAO;
import modelo.SaveGame;

public class ControleSave {

    private final SaveGameDAO saveDAO = new SaveGameDAO();

    public boolean salvar(int idArea, int posX, int posY) {
        try {
            SaveGame save = new SaveGame();
            save.setIdAreaAtual(idArea);
            save.setPosicaoX(posX);
            save.setPosicaoY(posY);
            save.setHpMaxAtual(50);
            save.setLuzMaxAtual(5);
            save.setPosturaMaxAtual(30);
            save.setFixerGradeAtual("9");

            saveDAO.salvar(save);
            return true;
        } catch (Exception e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
            return false;
        }
    }
}
