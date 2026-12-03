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
            save.setHpMaxAtual(100);
            save.setLuzMaxAtual(5);
            save.setPosturaMaxAtual(50);
            save.setFixerGradeAtual("9");

            saveDAO.salvar(save);
            return true;
        } catch (Exception e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
            return false;
        }
    }
}

//Aqui para salvar a posição do Danton, o nivel the fixer, postura maxima atual, etc, por enquanto so salva a area e a posX e Y, já que o resto é pre-definido para o combate
//So vai ser possivel salvar quando tiver a opção de mudar cartas (podem mudar a postura ou vida) e outros equipamentos.