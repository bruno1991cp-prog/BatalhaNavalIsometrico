import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

// Batalha Naval

public class jogo extends JFrame {
    private JComboBox<String> nivelCombo;
    private JLabel tirosLabel, statusLabel;
    private TabuleiroIsometrico tabuleiroVisual;

    private int tamanho, tirosRestantes, tirosUsados, partesRestantes;
    private int[][] tabuleiro;       // 0 = água; 1..5 = tipo de navio
    private boolean[][] tentativas;
    private boolean jogoAtivo;
    //guarda posição de cada segmento dentro do navio
    private int[][] indiceParte;

    //indica si a embracação esta na vertical
    private boolean[][] navioVertical;

    //spritsheets das embarcações
    private Image[] spritesNavios = new Image[6];
    private Image imagemAgua;
    private Image imagemSplash;

    //sistema de sons
    private javax.sound.sampled.Clip somAgua;
    private javax.sound.sampled.Clip somAcerto;
    private javax.sound.sampled.Clip somVitoria;
    private javax.sound.sampled.Clip somDerrota;
    private javax.sound.sampled.Clip somMusica;
    private boolean musicaLigada = false;
    private JButton musicaBotao;

    private final String[] nomes = {"", "Submarino", "Destroier",
            "Cruzador", "Encouraçado", "Porta-aviões"};
    private final int[] comprimentos = {0, 1, 2, 3, 4, 5};

    public jogo() {
        super("Batalha Naval - Edição Isométrica");
        carregarImagens();
        carregarSons();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(12, 39, 61));

        JLabel titulo = new JLabel("BATALHA NAVAL", SwingConstants.CENTER);
        titulo.setForeground(new Color(230, 244, 255));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 8, 8, 8));
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setOpaque(false);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        controles.setOpaque(false);
        JLabel nivel = new JLabel("Nível:");
        nivel.setForeground(Color.WHITE);
        controles.add(nivel);
        nivelCombo = new JComboBox<>(new String[]{
            "Fácil - 6x6 (30 tiros)",
            "Intermediário - 7x7 (35 tiros)",
            "Difícil - 8x8 (40 tiros)"
        });
        controles.add(nivelCombo);
        JButton novo = new JButton("Novo Jogo");
        controles.add(novo);

        musicaBotao = new JButton("Música: Off");
        musicaBotao.addActionListener(e -> alternarMusica());
        controles.add(musicaBotao);
        centro.add(controles, BorderLayout.NORTH);

        tabuleiroVisual = new TabuleiroIsometrico();
        centro.add(tabuleiroVisual, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new GridLayout(2, 1, 4, 4));
        rodape.setOpaque(false);
        tirosLabel = new JLabel("", SwingConstants.CENTER);
        tirosLabel.setForeground(Color.WHITE);
        tirosLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        statusLabel = new JLabel("Encontre todas as embarcações!", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(190, 220, 240));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rodape.add(tirosLabel);
        rodape.add(statusLabel);
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 10, 14, 10));
        add(rodape, BorderLayout.SOUTH);

        novo.addActionListener(e -> iniciarJogo());
        nivelCombo.addActionListener(e -> statusLabel.setText(
                "Nível alterado. Clique em Novo jogo para iniciar."));
        setMinimumSize(new Dimension(1000, 800));
        setSize(1980, 1080);
        setLocationRelativeTo(null);
        iniciarJogo();
    }

    private void carregarImagens() {
        imagemAgua = carregarImagem("assets/imagens/agua.png");
        imagemSplash = carregarImagem("assets/imagens/splash.png");
        spritesNavios[1] = carregarImagem("assets/imagens/submarino.png");
        spritesNavios[2] = carregarImagem("assets/imagens/destroier.png");
        spritesNavios[3] = carregarImagem("assets/imagens/cruzador.png");
        spritesNavios[4] = carregarImagem("assets/imagens/encouracado.png");
        spritesNavios[5] = carregarImagem("assets/imagens/porta_avioes.png");
    }

    private Image carregarImagem(String caminho) {
        java.io.File arquivo = new java.io.File(caminho);

        if (!arquivo.exists()){
            System.out.println("Imagem não encontrada: " + caminho);
            return null;
        }

        return new ImageIcon(caminho).getImage();
    }

    private void carregarSons() {
    somAgua = carregarSom("assets/sons/SplashErrou.wav");
    somAcerto = carregarSom("assets/sons/ExplosaoAcertou.wav");
    somVitoria = carregarSom("assets/sons/Vitoria.wav");
    somDerrota = carregarSom("assets/sons/GameOver.wav");
    somMusica = carregarSom("assets/sons/musica_fundo.wav");
}

private javax.sound.sampled.Clip carregarSom(String caminho) {
    try {
        java.io.File arquivo = new java.io.File(caminho);

        if (!arquivo.exists()) {
            System.out.println("Som não encontrado: " + caminho);
            return null;
        }

        javax.sound.sampled.AudioInputStream audio =
                javax.sound.sampled.AudioSystem.getAudioInputStream(arquivo);

        javax.sound.sampled.Clip clip =
                javax.sound.sampled.AudioSystem.getClip();

        clip.open(audio);
        audio.close();

        return clip;

    } catch (Exception e) {
        System.out.println("Erro ao carregar som: " + caminho);
        e.printStackTrace();
        return null;
    }
}

private void tocarSom(javax.sound.sampled.Clip som) {
    if (som != null) {
        if (som.isRunning()) {
            som.stop();
        }

        som.setFramePosition(0);
        som.start();
    }
}

private void alternarMusica() {

    if (somMusica == null) {
        statusLabel.setText("Não foi possível carregar a música.");
        return;
    }
    musicaLigada = !musicaLigada;

    if (musicaLigada) {
        somMusica.setFramePosition(0);

        somMusica.loop(
            javax.sound.sampled.Clip.LOOP_CONTINUOUSLY
        );
        musicaBotao.setText("Música: On");
    } else {
        somMusica.stop();

        musicaBotao.setText("Música: Off");
    }

}

    private void iniciarJogo() {
        int nivel = nivelCombo.getSelectedIndex();
        tamanho = nivel == 0 ? 6 : nivel == 1 ? 7 : 8;
        tirosRestantes = nivel == 0 ? 30 : nivel == 1 ? 35 : 40;
        int[] frota = nivel == 0
                ? new int[]{0, 4, 2, 1, 1, 1}
                : nivel == 1
                    ? new int[]{0, 4, 3, 1, 1, 1}
                    : new int[]{0, 6, 2, 2, 2, 1};

        tabuleiro = new int[tamanho][tamanho];
        tentativas = new boolean[tamanho][tamanho];

        indiceParte = new int[tamanho][tamanho];
        navioVertical = new boolean[tamanho][tamanho];

        tirosUsados = 0;
        partesRestantes = 0;
        jogoAtivo = true;

        ArrayList<Integer> navios = new ArrayList<>();
        for (int tipo = 1; tipo <= 5; tipo++) {
            for (int i = 0; i < frota[tipo]; i++) {
                navios.add(tipo);
                partesRestantes += comprimentos[tipo];
            }
        }
        navios.sort((a, b) -> Integer.compare(comprimentos[b], comprimentos[a]));
        if (!distribuir(navios, 0)) {
            JOptionPane.showMessageDialog(this, "Não foi possível distribuir a frota.");
            return;
        }
        tabuleiroVisual.repaint();
        atualizarTiros();
        statusLabel.setText("Clique em uma casa do tabuleiro para disparar.");
    }

    // Cada embarcação recebe orientação aleatória: horizontal OU vertical.
    private boolean distribuir(java.util.List<Integer> frota, int indice) {
        if (indice == frota.size()) return true;
        int tipo = frota.get(indice);
        int tamanhoNavio = comprimentos[tipo];
        ArrayList<int[]> opcoes = new ArrayList<>();
        for (int l = 0; l < tamanho; l++) {
            for (int c = 0; c < tamanho; c++) {
                opcoes.add(new int[]{l, c, 0}); // horizontal
                opcoes.add(new int[]{l, c, 1}); // vertical
            }
        }
        Collections.shuffle(opcoes);
        for (int[] op : opcoes) {
            int l = op[0], c = op[1];
            boolean vertical = op[2] == 1;
            if (!cabe(l, c, tamanhoNavio, vertical)) continue;
            //for (int p = 0; p < tamanhoNavio; p++)
                //tabuleiro[l + (vertical ? p : 0)][c + (vertical ? 0 : p)] = tipo;
            for (int p = 0; p < tamanhoNavio; p++) {
                int linha = l + (vertical ? p : 0);
                int coluna = c + (vertical ? 0 : p);

                tabuleiro[linha][coluna] = tipo;

                indiceParte[linha][coluna] = p;

                navioVertical[linha][coluna] = vertical;
            }
            if (distribuir(frota, indice + 1)) return true;
            //for (int p = 0; p < tamanhoNavio; p++)
                //tabuleiro[l + (vertical ? p : 0)][c + (vertical ? 0 : p)] = 0;
            for (int p = 0; p < tamanhoNavio; p++) {
                int linha = l + (vertical ? p : 0);
                int coluna = c + (vertical ? 0 : p);

                tabuleiro[linha][coluna] = 0;
                indiceParte[linha][coluna] = 0;
                navioVertical[linha][coluna] = false;
            }
        }
        return false;
    }

    private boolean cabe(int l, int c, int comp, boolean vertical) {
        if (vertical && l + comp > tamanho) return false;
        if (!vertical && c + comp > tamanho) return false;
        for (int p = 0; p < comp; p++)
            if (tabuleiro[l + (vertical ? p : 0)][c + (vertical ? 0 : p)] != 0)
                return false;
        return true;
    }

    private void atirar(int l, int c) {
        if (!jogoAtivo || l < 0 || c < 0 || l >= tamanho || c >= tamanho
                || tentativas[l][c]) return;
        tentativas[l][c] = true;
        tirosRestantes--;
        tirosUsados++;
        if (tabuleiro[l][c] == 0) {
            tocarSom(somAgua);

            statusLabel.setText(
                "Água! Você não atingiu nenhuma embarcação.");

        } else {
            int tipo = tabuleiro[l][c];

            partesRestantes--;

            tocarSom(somAcerto);

            statusLabel.setText(
                "ACERTO! Você atingiu: " + nomes[tipo] + ".");
        }
        
        atualizarTiros();
        if (partesRestantes == 0) {
            jogoAtivo = false;
            tocarSom(somVitoria);
            statusLabel.setText("VITÓRIA! Frota encontrada em " + tirosUsados + " tiros.");
            revelar();
            JOptionPane.showMessageDialog(this,
                    "Parabéns! Você encontrou toda a frota em " + tirosUsados + " tiros!",
                    "Vitória", JOptionPane.INFORMATION_MESSAGE);
        } else if (tirosRestantes == 0) {
            jogoAtivo = false;
            tocarSom(somDerrota);
            statusLabel.setText("FIM DE JOGO! Faltaram " + partesRestantes + " partes.");
            revelar();
            JOptionPane.showMessageDialog(this,
                    "Seus tiros acabaram! Ainda faltavam " + partesRestantes + " partes.",
                    "Fim de jogo", JOptionPane.WARNING_MESSAGE);
        }
        tabuleiroVisual.repaint();
    }

    private void revelar() {
        for (int l = 0; l < tamanho; l++)
            for (int c = 0; c < tamanho; c++)
                if (tabuleiro[l][c] != 0) tentativas[l][c] = true;
        tabuleiroVisual.repaint();
    }

    private void atualizarTiros() {
        tirosLabel.setText("Tiros restantes: " + tirosRestantes
                + "     |     Tiros utilizados: " + tirosUsados);
    }

    /**
     * Tabuleiro 2D isométrico: cada casa é um losango.
     * A transformação é apenas visual; a matriz e as regras continuam normais.
     */
    private class TabuleiroIsometrico extends JPanel {
        private final int larguraCasa = 200;
        private final int alturaCasa = 70;
        private int origemX, origemY;

        TabuleiroIsometrico() {
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int[] pos = converterClique(e.getX(), e.getY());
                    if (pos != null) atirar(pos[0], pos[1]);
                }
            });
        }

        private int[] centro(int l, int c) {
            int x = origemX + (c - l) * larguraCasa / 2;
            int y = origemY + (c + l) * alturaCasa / 2;
            return new int[]{x, y};
        }

        private int[] converterClique(int x, int y) {
            double dx = x - origemX;
            double dy = y - origemY;
            int c = (int)Math.round(dx / larguraCasa + dy / alturaCasa);
            int l = (int)Math.round(dy / alturaCasa - dx / larguraCasa);
            if (l < 0 || c < 0 || l >= tamanho || c >= tamanho) return null;
            int[] p = centro(l, c);
            double a = Math.abs((x - p[0]) / (larguraCasa / 2.0))
                     + Math.abs((y - p[1]) / (alturaCasa / 2.0));
            return a <= 1.12 ? new int[]{l, c} : null;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (tabuleiro == null) return;
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int boardW = (tamanho * larguraCasa);
            int boardH = (tamanho * alturaCasa);

            origemX = (getWidth() - boardW) / 2 + larguraCasa / 2 + 320;
            origemY = Math.max(80, (getHeight() - boardH) / 2);

            // Sombra e profundidade para dar aparência de tabuleiro 2.5D.
            Polygon sombra = losango(origemX, origemY + tamanho * alturaCasa / 2 + 12,
                    tamanho * larguraCasa / 2, tamanho * alturaCasa / 2);
            g2.setColor(new Color(0, 0, 0, 75));
            g2.translate(0, 12);
            g2.fillPolygon(sombra);
            g2.translate(0, -12);

            for (int l = 0; l < tamanho; l++) {
                for (int c = 0; c < tamanho; c++) {
                    int[] p = centro(l, c);
                    Polygon tile = new Polygon(
                        new int[]{p[0], p[0] + larguraCasa/2, p[0], p[0] - larguraCasa/2},
                        new int[]{p[1] - alturaCasa/2, p[1], p[1] + alturaCasa/2, p[1]}, 4);

                    Color agua = ((l + c) % 2 == 0)
                            ? new Color(42, 139, 190) : new Color(34, 119, 169);
                    g2.setColor(agua);
                    g2.fillPolygon(tile);
                    g2.setColor(new Color(135, 213, 235));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawPolygon(tile);

                    if (tentativas[l][c]) {
                       if (tabuleiro[l][c] == 0) {
                            desenharAgua(g2, p[0], p[1], l, c);
                        } else if (tentativas[l][c]) {
                            desenharParteNavio(g2, p[0], p[1], l, c);
                        } 
                    }
                }
            }
            g2.dispose();
        }

        private Polygon losango(int cx, int cy, int rx, int ry) {
            return new Polygon(new int[]{cx, cx+rx, cx, cx-rx},
                    new int[]{cy-ry, cy, cy+ry, cy}, 4);
        }

        private void desenharAgua(Graphics2D g, int x, int y, int l, int c) {
            
            Image imagem = imagemAgua;

            if (tentativas[l][c] && tabuleiro[l][c] == 0) {
                imagem = imagemSplash;
            }
            if (imagem != null) {
                g.drawImage(
                    imagem,
                    x - larguraCasa / 2,
                    y - alturaCasa / 2,
                    larguraCasa,
                    alturaCasa,
                    this
                );
            }
        }

        private void desenharParteNavio(Graphics2D g, int x, int y, int l, int c) {
            int tipo = tabuleiro[l][c];
            int parte = indiceParte[l][c];

            Image sprite = spritesNavios[tipo];

            if (sprite == null) {
                // Desenho alternativo caso a imagem não seja encontrada.
                g.setColor(new Color(38, 49, 60));
                g.fillRoundRect(x - 16, y - 7, 32, 14, 6, 6);

                g.setColor(new Color(240, 90, 55));
                g.setStroke(new BasicStroke(2.5f));
                g.drawLine(x - 11, y - 12, x + 11, y + 10);
                g.drawLine(x + 11, y - 12, x - 11, y + 10);

                return;
            }

            // Cada Spritesheet possui quadros lado a lado.
            int quantidadePartes = comprimentos[tipo];

            int larguraQuadro = sprite.getWidth(null) / quantidadePartes;
            int alturaQuadro = sprite.getHeight(null);

            int origemX = parte * larguraQuadro;

            Graphics2D g2 = (Graphics2D) g.create();

            // Ajusta o segmento ao espaço da casa isométrica.
            int larguraDesenho = 54;
            int alturaDesenho = 30;

            // Ângulos de inclinação do tabuleiro isométrico
            double angulo;

            if (navioVertical[l][c]) {
                angulo = 30; // Embarcação vertical
            } else {
                angulo = -30; // Embarcação horizontal
            }

            // Posiciona e rotaciona o segmento
            g2.translate(x, y);
            g2.rotate(Math.toRadians(angulo));

            g2.drawImage(sprite,
                -larguraDesenho / 2,
                -alturaDesenho / 2,
                larguraDesenho,
                alturaDesenho,
                origemX, 0,
                origemX + larguraQuadro, alturaQuadro,
                this);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new jogo().setVisible(true));
    }
}