package modelo;

public class Equipamento {

    private int idEquipamento;
    private String nome;
    private String descricao;
    private String efeitoEquipamento;

    public Equipamento() {

    }

    public Equipamento(int idEquipamento, String nome, String descricao, String efeitoEquipamento) {
        this.idEquipamento = idEquipamento;
        this.nome = nome;
        this.descricao = descricao;
        this.efeitoEquipamento = efeitoEquipamento;
    }

    public int getIdEquipamento() {
        return idEquipamento;
    }

    public void setIdEquipamento(int idEquipamento) {
        this.idEquipamento = idEquipamento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getEfeitoEquipamento() {
        return efeitoEquipamento;
    }

    public void setEfeitoEquipamento(String efeitoEquipamento){
        this.efeitoEquipamento = efeitoEquipamento;
    }
}