package com.fadev.simulado_ac2_mobile;

public class Tarefa {
    private String id;
    private String titulo;
    private String disciplina;
    private String dataEntrega;
    private String prioridade;
    private String descricao;
    private boolean concluida;

    public Tarefa() {}

    public Tarefa(String id, String titulo, String disciplina, String dataEntrega, String prioridade, String descricao, boolean concluida) {
        this.id = id;
        this.titulo = titulo;
        this.disciplina = disciplina;
        this.dataEntrega = dataEntrega;
        this.prioridade = prioridade;
        this.descricao = descricao;
        this.concluida = concluida;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDisciplina() { return disciplina; }
    public String getDataEntrega() { return dataEntrega; }
    public String getPrioridade() { return prioridade; }
    public String getDescricao() { return descricao; }
    public boolean isConcluida() { return concluida; }

    public void setId(String id) { this.id = id; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }
    public void setDataEntrega(String dataEntrega) { this.dataEntrega = dataEntrega; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setConcluida(boolean concluida) { this.concluida = concluida; }
}
