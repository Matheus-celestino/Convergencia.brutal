package br.com.convergenciabrutal;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class App {
    static final String DB_URL = "jdbc:sqlite:convergencia_brutal_v2.db";
    static final Color GREEN = new Color(20, 105, 53), GREEN_HOVER = new Color(30, 140, 70);
    static final Color NEON = new Color(110, 255, 150), TEXT = new Color(225, 245, 226), LINE = new Color(40, 160, 85);
    static final Color FIELD = new Color(8, 22, 13), PANEL = new Color(3, 9, 5, 190), DANGER = new Color(255, 120, 120);

    record Habilidade(String descricao, String tipo, int custo) {}
    record Pericia(String nome, int maestria) {}
    record Ficha(String nome, int vertente, int c, int m, int e, int v, int hp, int qa, int np, int pe, int hpAtual, int peAtual,
                 List<Habilidade> habilidades, List<Pericia> pericias) {}

    JFrame frame;
    final CardLayout cards = new CardLayout();
    final JPanel screens = new JPanel(cards);
    final Map<String, Component> current = new HashMap<>();
    final BufferedImage background = loadBackground();
    String loggedKey; // chave derivada da senha: é a chave primária do personagem

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { Class.forName("org.sqlite.JDBC"); DB.init(); new App().start(); }
            catch (Exception e) { JOptionPane.showMessageDialog(null, "Erro ao iniciar: " + e.getMessage()); }
        });
    }

    void start() {
        frame = new JFrame("Convergência brutal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 650));
        frame.setSize(1100, 760);
        frame.setLocationRelativeTo(null);
        swap("home", homeScreen());
        frame.setContentPane(screens);
        frame.setVisible(true);
        requireLogin();                      // popup de acesso antes da primeira tela
    }

    /** Pede login; perfil novo vai direto para o cadastro. Fechar o popup encerra o programa. */
    void requireLogin() {
        int r = loginDialog();
        if (r == 0) System.exit(0);
        if (r == 2) openCadastro();
    }

    /** Volta ao estado deslogado (as alterações da ficha já foram salvas antes de chamar). */
    void logoff() {
        loggedKey = null;
        for (String n : new String[]{"ficha", "cadastro"}) {
            Component old = current.remove(n);
            if (old != null) screens.remove(old);
        }
        show("home");
        requireLogin();
    }

    void swap(String name, JComponent comp) {
        Component old = current.put(name, comp);
        if (old != null) screens.remove(old);
        screens.add(comp, name);
        screens.revalidate();
        cards.show(screens, name);
    }

    void show(String name) { cards.show(screens, name); }

    // ---------- visual ----------

    /** Fundo.png convertido para preto e verde, mantendo o padrão de espirais. */
    static BufferedImage loadBackground() {
        try (InputStream in = App.class.getResourceAsStream("/fundo.png")) {
            if (in == null) return null;
            BufferedImage src = ImageIO.read(in);
            BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < src.getHeight(); y++)
                for (int x = 0; x < src.getWidth(); x++) {
                    int p = src.getRGB(x, y), r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                    double lum = Math.min(1.0, (0.30 * r + 0.59 * g + 0.11 * b) / 255.0 * 1.15);
                    out.setRGB(x, y, ((int) (lum * 22) << 16) | ((int) (lum * 175) << 8) | (int) (lum * 70));
                }
            return out;
        } catch (Exception e) { return null; }
    }

    JPanel backgroundPanel(LayoutManager lm) {
        return new JPanel(lm) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (background != null) {
                    double s = Math.max((double) getWidth() / background.getWidth(), (double) getHeight() / background.getHeight());
                    int w = (int) (background.getWidth() * s), h = (int) (background.getHeight() * s);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.drawImage(background, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
                }
                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
    }

    /** Caixa preta translúcida com borda verde arredondada. */
    static class Caixa extends JPanel {
        Caixa(LayoutManager lm) { super(lm); setOpaque(false); setBorder(new EmptyBorder(10, 14, 10, 14)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PANEL);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
            g2.dispose();
        }
    }

    static JLabel label(String t, Color c, int size, int style) {
        JLabel l = new JLabel(t);
        l.setForeground(c);
        l.setFont(new Font("Serif", style, size));
        return l;
    }

    static JButton button(String text, Runnable action, int w, int h) {
        JButton b = new JButton(text);
        Dimension d = new Dimension(w, h);
        b.setPreferredSize(d); b.setMinimumSize(d); b.setMaximumSize(d);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(GREEN);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(new Color(100, 190, 120), 2, true), new EmptyBorder(6, 12, 6, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(GREEN_HOVER); }
            public void mouseExited(MouseEvent e) { b.setBackground(GREEN); }
        });
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Botão pequeno e discreto de logoff. */
    static JButton logoffButton(Runnable action) {
        JButton b = new JButton("logoff");
        Color idle = new Color(110, 160, 125);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setForeground(idle);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setToolTipText("Salvar e sair do perfil");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(NEON); }
            public void mouseExited(MouseEvent e) { b.setForeground(idle); }
        });
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Botão com seta desenhada (evita depender de glifos da fonte). */
    static JButton arrow(boolean right, Runnable action) { return arrow(right, action, 44, 40); }

    static JButton arrow(boolean right, Runnable action, int w, int h) {
        JButton b = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? GREEN_HOVER : GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                int cx = getWidth() / 2, cy = getHeight() / 2, s = Math.min(8, getHeight() / 3);
                int[] xs = right ? new int[]{cx - s / 2, cx - s / 2, cx + s} : new int[]{cx + s / 2, cx + s / 2, cx - s};
                g2.fillPolygon(xs, new int[]{cy - s, cy + s, cy}, 3);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(w, h));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    static void styleField(JComponent c) {
        c.setBackground(FIELD);
        c.setForeground(TEXT);
        c.setBorder(new CompoundBorder(new LineBorder(LINE, 1), new EmptyBorder(3, 6, 3, 6)));
        if (c instanceof JTextField t) t.setCaretColor(NEON);
    }

    static JSpinner spinner(int init, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(init, min, max, 1));
        JFormattedTextField tf = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
        tf.setBackground(FIELD); tf.setForeground(TEXT); tf.setCaretColor(NEON); tf.setDisabledTextColor(TEXT);
        s.setBorder(new LineBorder(LINE, 1));
        return s;
    }

    static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setBackground(FIELD); c.setForeground(TEXT);
        return c;
    }

    static void row(JPanel p, int y, String text, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y; g.insets = new Insets(4, 6, 4, 6); g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; p.add(label(text, TEXT, 15, Font.PLAIN), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; p.add(c, g);
    }

    static TitledBorder titled(String t) {
        TitledBorder tb = new TitledBorder(new LineBorder(LINE, 1, true), t);
        tb.setTitleColor(NEON);
        tb.setTitleFont(new Font("Serif", Font.BOLD, 16));
        return tb;
    }

    static JList<String> styledList(DefaultListModel<String> m) {
        JList<String> l = new JList<>(m);
        l.setBackground(FIELD); l.setForeground(TEXT);
        l.setSelectionBackground(GREEN); l.setSelectionForeground(Color.WHITE);
        return l;
    }

    void message(String s) { JOptionPane.showMessageDialog(frame, s, "Convergência brutal", JOptionPane.INFORMATION_MESSAGE); }
    void alert(String s) { JOptionPane.showMessageDialog(frame, s, "Convergência brutal", JOptionPane.WARNING_MESSAGE); }

    // ---------- login (popup ao abrir o programa) ----------

    /** @return 0 = cancelou, 1 = entrou, 2 = criou perfil novo */
    int loginDialog() {
        JDialog d = new JDialog(frame, "Acesso", true);
        JPasswordField pw = new JPasswordField(18);
        styleField(pw);
        JLabel status = label(" ", DANGER, 14, Font.PLAIN);
        int[] result = {0};
        Runnable enter = () -> {
            try {
                String key = DB.auth(new String(pw.getPassword()));
                if (key == null) { status.setText("Senha incorreta ou perfil inexistente."); return; }
                loggedKey = key; result[0] = 1; d.dispose();
            } catch (Exception ex) { status.setText(ex.getMessage()); }
        };
        Runnable create = () -> {
            try {
                String s = new String(pw.getPassword());
                if (s.length() < 4) { status.setText("A senha precisa ter pelo menos 4 caracteres."); return; }
                loggedKey = DB.register(s); result[0] = 2; d.dispose();
            } catch (Exception ex) { status.setText(ex.getMessage()); }
        };
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(5, 12, 8));
        p.setBorder(new CompoundBorder(new LineBorder(LINE, 2), new EmptyBorder(22, 28, 22, 28)));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridwidth = 2; g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0; p.add(label("Convergência brutal", NEON, 28, Font.BOLD), g);
        g.gridy = 1; p.add(label("Digite sua senha para entrar ou crie um novo perfil:", TEXT, 14, Font.PLAIN), g);
        g.gridy = 2; p.add(pw, g);
        g.gridy = 3; p.add(status, g);
        g.gridy = 4; g.gridwidth = 1; g.weightx = 1;
        g.gridx = 0; p.add(button("ENTRAR", enter, 150, 44), g);
        g.gridx = 1; p.add(button("CRIAR NOVO PERFIL", create, 210, 44), g);
        pw.addActionListener(e -> enter.run());
        d.setContentPane(p);
        d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        d.pack();
        d.setLocationRelativeTo(frame);
        d.setVisible(true);
        return result[0];
    }

    // ---------- tela inicial ----------

    JPanel homeScreen() {
        JPanel bg = backgroundPanel(new BorderLayout());
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel title = label("Convergência brutal", NEON, 46, Font.BOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 40, 0));
        content.add(title);
        String[] names = {"CADASTRAR PERSONAGEM", "VER FICHA", "ROLAR DADOS"};
        Runnable[] actions = {this::openCadastro, this::openFicha, this::dicePopup};
        for (int i = 0; i < 3; i++) {
            JButton b = button(names[i], actions[i], 390, 58);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setFont(new Font("SansSerif", Font.BOLD, 17));
            content.add(b);
            if (i < 2) content.add(Box.createVerticalStrut(18));
        }
        JPanel mid = new JPanel(new GridBagLayout()); mid.setOpaque(false); mid.add(content);
        bg.add(mid, BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8)); south.setOpaque(false);
        south.add(logoffButton(this::logoff));
        bg.add(south, BorderLayout.SOUTH);
        return bg;
    }

    // ---------- cadastro ----------

    void openCadastro() {
        try {
            if (DB.hasCharacter(loggedKey)) {
                message("Este perfil já possui um personagem cadastrado. Abrindo a ficha.");
                openFicha();
                return;
            }
            swap("cadastro", cadastroScreen());
        } catch (Exception e) { alert(e.getMessage()); }
    }

    static int[] calc(int vert, int C, int M, int E) { // {HP, QA, NP, PE}
        return switch (vert) {
            case 1 -> new int[]{C * M * E, Math.abs(C - E), M + E, C * M};
            case 2 -> new int[]{C * M * E, C * M, Math.abs(C - E), M + E};
            case 3 -> new int[]{C * M * E, E + M, C * M, Math.abs(C - E)};
            case 4 -> new int[]{C * M * E, E + M, Math.abs(C - E), C * M};
            default -> new int[]{0, 0, 0, 0};
        };
    }

    JPanel cadastroScreen() {
        JTextField nome = new JTextField(16);
        styleField(nome);
        JComboBox<Integer> vert = combo(new Integer[]{1, 2, 3, 4, 5});
        JSpinner C = spinner(1, 0, 9999), M = spinner(1, 0, 9999), E = spinner(1, 0, 9999), V = spinner(1, 0, 9999);
        JSpinner hp = spinner(0, 0, 99999999), qa = spinner(0, 0, 99999999), np = spinner(0, 0, 99999999), pe = spinner(0, 0, 99999999);
        List<Habilidade> habs = new ArrayList<>();
        List<Pericia> pers = new ArrayList<>();
        DefaultListModel<String> habModel = new DefaultListModel<>(), perModel = new DefaultListModel<>();
        JLabel budget = label(" ", NEON, 16, Font.BOLD);
        JLabel hint = label("Vertentes 1 a 4 calculam os stats; na vertente 5 você digita os valores.", TEXT, 12, Font.ITALIC);
        boolean[] updating = {false};

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            if (updating[0]) return;
            int v = (int) vert.getSelectedItem();
            boolean manual = v == 5;
            if (!manual) {
                int[] s = calc(v, (int) C.getValue(), (int) M.getValue(), (int) E.getValue());
                updating[0] = true;
                hp.setValue(s[0]); qa.setValue(s[1]); np.setValue(s[2]); pe.setValue(s[3]);
                updating[0] = false;
            }
            for (JSpinner s : new JSpinner[]{hp, qa, np, pe}) s.setEnabled(manual);
            int total = (int) qa.getValue(), used = used(habs, pers);
            budget.setText("Pontos de QA: usados " + used + " de " + total + " — restantes " + (total - used));
            budget.setForeground(used > total ? DANGER : NEON);
        };
        vert.addActionListener(e -> refresh[0].run());
        for (JSpinner s : new JSpinner[]{C, M, E, V, hp, qa, np, pe}) s.addChangeListener(e -> refresh[0].run());

        // habilidades
        JTextField hDesc = new JTextField(14); styleField(hDesc);
        JComboBox<String> hTipo = combo(new String[]{"C", "M", "E", "V"});
        JSpinner hCusto = spinner(0, 0, 9999);
        JList<String> hList = styledList(habModel);
        JButton hAdd = button("ADICIONAR", () -> {
            if (hDesc.getText().isBlank()) { alert("Informe a descrição da habilidade."); return; }
            if (used(habs, pers) + 1 > (int) qa.getValue()) { alert("Sem pontos de QA disponíveis para mais uma habilidade."); return; }
            Habilidade h = new Habilidade(hDesc.getText().trim(), (String) hTipo.getSelectedItem(), (int) hCusto.getValue());
            habs.add(h);
            habModel.addElement(h.descricao() + " — tipo " + h.tipo() + " · custo " + h.custo());
            hDesc.setText(""); refresh[0].run();
        }, 130, 34);
        JButton hDel = button("REMOVER", () -> {
            int i = hList.getSelectedIndex();
            if (i >= 0) { habs.remove(i); habModel.remove(i); refresh[0].run(); }
        }, 130, 34);
        JPanel hForm = new JPanel(new GridBagLayout()); hForm.setOpaque(false);
        hForm.setBorder(titled("Habilidades (1 ponto de QA cada)"));
        row(hForm, 0, "Descrição", hDesc); row(hForm, 1, "Tipo", hTipo); row(hForm, 2, "Custo", hCusto);
        JPanel hBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2)); hBtns.setOpaque(false); hBtns.add(hAdd); hBtns.add(hDel);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.gridy = 3; g2.gridx = 0; g2.gridwidth = 2; g2.fill = GridBagConstraints.HORIZONTAL; hForm.add(hBtns, g2);
        JScrollPane hScroll = new JScrollPane(hList); hScroll.setBorder(new LineBorder(LINE)); hScroll.setPreferredSize(new Dimension(300, 70));
        g2.gridy = 4; g2.weighty = 1; g2.fill = GridBagConstraints.BOTH; hForm.add(hScroll, g2);
        g2.weighty = 0; g2.fill = GridBagConstraints.HORIZONTAL;

        // perícias
        JTextField pNome = new JTextField(14); styleField(pNome);
        JSpinner pMaestria = spinner(1, 1, 999);
        JList<String> pList = styledList(perModel);
        JButton pAdd = button("ADICIONAR", () -> {
            if (pNome.getText().isBlank()) { alert("Informe o nome da perícia."); return; }
            int m = (int) pMaestria.getValue();
            if (used(habs, pers) + m > (int) qa.getValue()) { alert("Pontos de QA insuficientes para essa maestria."); return; }
            Pericia p = new Pericia(pNome.getText().trim(), m);
            pers.add(p);
            perModel.addElement(p.nome() + " — maestria " + p.maestria());
            pNome.setText(""); refresh[0].run();
        }, 130, 34);
        JButton pDel = button("REMOVER", () -> {
            int i = pList.getSelectedIndex();
            if (i >= 0) { pers.remove(i); perModel.remove(i); refresh[0].run(); }
        }, 130, 34);
        JPanel pForm = new JPanel(new GridBagLayout()); pForm.setOpaque(false);
        pForm.setBorder(titled("Perícias (maestria consome QA)"));
        row(pForm, 0, "Nome", pNome); row(pForm, 1, "Maestria", pMaestria);
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2)); pBtns.setOpaque(false); pBtns.add(pAdd); pBtns.add(pDel);
        g2.gridy = 2; pForm.add(pBtns, g2);
        JScrollPane pScroll = new JScrollPane(pList); pScroll.setBorder(new LineBorder(LINE)); pScroll.setPreferredSize(new Dimension(300, 70));
        g2.gridy = 3; g2.weighty = 1; g2.fill = GridBagConstraints.BOTH; pForm.add(pScroll, g2);

        // coluna esquerda
        JPanel left = new JPanel(new GridBagLayout()); left.setOpaque(false);
        left.setBorder(titled("Personagem"));
        row(left, 0, "Nome", nome); row(left, 1, "Vertente", vert);
        row(left, 2, "Atributo C", C); row(left, 3, "Atributo M", M); row(left, 4, "Atributo E", E); row(left, 5, "Atributo V", V);
        row(left, 6, "HP", hp); row(left, 7, "QA", qa); row(left, 8, "NP", np); row(left, 9, "PE", pe);
        GridBagConstraints g3 = new GridBagConstraints();
        g3.gridy = 10; g3.gridx = 0; g3.gridwidth = 2; g3.weighty = 1; g3.anchor = GridBagConstraints.NORTHWEST; g3.insets = new Insets(6, 6, 2, 6);
        left.add(hint, g3);

        JPanel right = new JPanel(new GridBagLayout()); right.setOpaque(false);
        GridBagConstraints gr = new GridBagConstraints();
        gr.gridx = 0; gr.fill = GridBagConstraints.BOTH; gr.weightx = 1; gr.insets = new Insets(0, 0, 8, 0);
        gr.gridy = 0; gr.weighty = 0; right.add(budget, gr);
        gr.gridy = 1; gr.weighty = 1; right.add(hForm, gr);
        gr.gridy = 2; right.add(pForm, gr);

        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1; gc.insets = new Insets(0, 0, 0, 12);
        gc.gridx = 0; gc.weightx = 0.42; center.add(left, gc);
        gc.gridx = 1; gc.weightx = 0.58; gc.insets = new Insets(0, 0, 0, 0); center.add(right, gc);

        JButton save = button("SALVAR PERSONAGEM", () -> {
            if (nome.getText().isBlank()) { alert("Informe o nome do personagem."); return; }
            int total = (int) qa.getValue(), used = used(habs, pers);
            if (used > total) { alert("Habilidades + maestria das perícias (" + used + ") passam do QA (" + total + ")."); return; }
            if (used < total) { alert("Distribua todos os pontos de QA entre habilidades e perícias. Restam " + (total - used) + "."); return; }
            Ficha f = new Ficha(nome.getText().trim(), (int) vert.getSelectedItem(), (int) C.getValue(), (int) M.getValue(),
                    (int) E.getValue(), (int) V.getValue(), (int) hp.getValue(), total, (int) np.getValue(), (int) pe.getValue(), (int) hp.getValue(), (int) pe.getValue(),
                    new ArrayList<>(habs), new ArrayList<>(pers));
            try { DB.save(loggedKey, f); message("Personagem cadastrado!"); openFicha(); }
            catch (Exception ex) { alert(ex.getMessage()); }
        }, 270, 46);
        JButton back = button("VOLTAR", () -> show("home"), 150, 46);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4)); buttons.setOpaque(false);
        buttons.add(save); buttons.add(back);

        Caixa card = new Caixa(new BorderLayout(10, 10));
        card.add(label("Cadastrar personagem", NEON, 30, Font.BOLD), BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        refresh[0].run();

        JPanel bg = backgroundPanel(new BorderLayout());
        bg.setBorder(new EmptyBorder(18, 24, 18, 24));
        bg.add(card, BorderLayout.CENTER);
        return bg;
    }

    static int used(List<Habilidade> habs, List<Pericia> pers) {
        return habs.size() + pers.stream().mapToInt(Pericia::maestria).sum();
    }

    // ---------- ficha ----------

    void openFicha() {
        try {
            Ficha f = DB.load(loggedKey);
            if (f == null) { alert("Este perfil ainda não tem personagem. Cadastre um primeiro."); openCadastro(); return; }
            swap("ficha", fichaScreen(f));
        } catch (Exception e) { alert(e.getMessage()); }
    }

    JPanel fichaScreen(Ficha f) {
        JPanel bg = backgroundPanel(new GridBagLayout());
        bg.setBorder(new EmptyBorder(18, 24, 18, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.insets = new Insets(6, 6, 6, 6);

        // topo: nome | vertente | stats
        Caixa nome = new Caixa(new BorderLayout());
        nome.add(label(f.nome(), NEON, 32, Font.BOLD), BorderLayout.CENTER);
        Caixa vert = new Caixa(new GridLayout(2, 1));
        vert.add(label("Vertente", TEXT, 13, Font.PLAIN)); vert.add(label(String.valueOf(f.vertente()), NEON, 30, Font.BOLD));
        JPanel topLeft = new JPanel(new GridBagLayout()); topLeft.setOpaque(false);
        GridBagConstraints t = new GridBagConstraints();
        t.fill = GridBagConstraints.BOTH; t.weighty = 1; t.insets = new Insets(0, 0, 0, 12);
        t.gridx = 0; t.weightx = 1; topLeft.add(nome, t);
        t.gridx = 1; t.weightx = 0; t.insets = new Insets(0, 0, 0, 0); vert.setPreferredSize(new Dimension(110, 70)); topLeft.add(vert, t);
        g.gridx = 0; g.gridy = 0; g.weightx = 0.60; g.weighty = 0; bg.add(topLeft, g);

        int[] cur = {f.hpAtual(), f.peAtual()};
        Caixa stats = new Caixa(new GridBagLayout());
        String[] sn = {"HP", "NP", "QA", "PE"};
        GridBagConstraints sc = new GridBagConstraints();
        sc.fill = GridBagConstraints.BOTH; sc.weighty = 1; sc.insets = new Insets(0, 4, 0, 4);
        for (int i = 0; i < 4; i++) {
            boolean adj = i == 0 || i == 3;           // HP e PE: valor atual ajustável por setas
            int idx = i == 0 ? 0 : 1;
            int total = switch (i) { case 0 -> f.hp(); case 1 -> f.np(); case 2 -> f.qa(); default -> f.pe(); };
            JPanel cell = new JPanel(new BorderLayout(0, 2)); cell.setOpaque(false);
            JLabel a = label(sn[i], TEXT, 14, Font.BOLD);
            a.setHorizontalAlignment(SwingConstants.CENTER);
            cell.add(a, BorderLayout.NORTH);
            if (adj) {
                JLabel val = label(cur[idx] + "/" + total, NEON, 22, Font.BOLD);
                val.setHorizontalAlignment(SwingConstants.CENTER);
                JPanel line = new JPanel(new BorderLayout(2, 0)); line.setOpaque(false);
                line.add(arrow(false, () -> adjust(cur, idx, -1, total, val), 24, 28), BorderLayout.WEST);
                line.add(val, BorderLayout.CENTER);
                line.add(arrow(true, () -> adjust(cur, idx, 1, total, val), 24, 28), BorderLayout.EAST);
                cell.add(line, BorderLayout.CENTER);
            } else {
                JLabel val = label(String.valueOf(total), NEON, 24, Font.BOLD);
                val.setHorizontalAlignment(SwingConstants.CENTER);
                cell.add(val, BorderLayout.CENTER);
            }
            sc.gridx = i; sc.weightx = adj ? 1.7 : 1; stats.add(cell, sc);
        }
        g.gridx = 1; g.weightx = 0.40; bg.add(stats, g);

        // coluna esquerda: C, M, E, V
        JPanel attrs = new JPanel(new GridLayout(4, 1, 0, 10)); attrs.setOpaque(false);
        String[] an = {"C", "M", "E", "V"};
        int[] av = {f.c(), f.m(), f.e(), f.v()};
        for (int i = 0; i < 4; i++) {
            Caixa b = new Caixa(new BorderLayout(12, 0));
            b.add(label(an[i], TEXT, 40, Font.BOLD), BorderLayout.WEST);
            JLabel val = label(String.valueOf(av[i]), NEON, 46, Font.BOLD);
            val.setHorizontalAlignment(SwingConstants.CENTER);
            b.add(val, BorderLayout.CENTER);
            attrs.add(b);
        }
        g.gridx = 0; g.gridy = 1; g.weighty = 0.62; bg.add(attrs, g);

        // perícias (clicar rola d20 × maestria)
        Caixa per = new Caixa(new BorderLayout(0, 8));
        per.add(label("PERÍCIAS", TEXT, 20, Font.BOLD), BorderLayout.NORTH);
        JTextArea result = new JTextArea("Clique em uma perícia para testá-la.", 5, 18);
        result.setEditable(false); result.setOpaque(false); result.setLineWrap(true); result.setWrapStyleWord(true);
        result.setForeground(NEON); result.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        JPanel list = new JPanel(); list.setOpaque(false); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        if (f.pericias().isEmpty()) list.add(label("Nenhuma perícia cadastrada.", TEXT, 14, Font.ITALIC));
        for (Pericia p : f.pericias()) {
            JButton b = button(p.nome() + "  ·  maestria " + p.maestria(), () -> result.setText(rollSkill(f, p)), 200, 40);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            list.add(b); list.add(Box.createVerticalStrut(6));
        }
        JScrollPane sp = new JScrollPane(list);
        sp.setOpaque(false); sp.getViewport().setOpaque(false); sp.setBorder(null);
        per.add(sp, BorderLayout.CENTER);
        per.add(result, BorderLayout.SOUTH);
        g.gridx = 1; bg.add(per, g);

        // habilidades (caixinha no canto: pontos usados)
        Caixa hab = new Caixa(new BorderLayout(0, 6));
        JPanel head = new JPanel(new BorderLayout()); head.setOpaque(false);
        head.add(label("HABILIDADES", TEXT, 20, Font.BOLD), BorderLayout.WEST);
        Caixa pts = new Caixa(new BorderLayout());
        pts.setBorder(new EmptyBorder(2, 10, 2, 10));
        pts.add(label(f.habilidades().size() + " pts", NEON, 18, Font.BOLD), BorderLayout.CENTER);
        head.add(pts, BorderLayout.EAST);
        hab.add(head, BorderLayout.NORTH);
        StringBuilder sb = new StringBuilder();
        for (Habilidade h : f.habilidades())
            sb.append("• ").append(h.descricao()).append("   [tipo ").append(h.tipo()).append(" · custo ").append(h.custo()).append("]\n");
        if (sb.length() == 0) sb.append("Nenhuma habilidade cadastrada.");
        JTextArea habText = new JTextArea(sb.toString());
        habText.setEditable(false); habText.setOpaque(false); habText.setLineWrap(true); habText.setWrapStyleWord(true);
        habText.setForeground(TEXT); habText.setFont(new Font("SansSerif", Font.PLAIN, 15));
        JScrollPane hs = new JScrollPane(habText);
        hs.setOpaque(false); hs.getViewport().setOpaque(false); hs.setBorder(null);
        hab.add(hs, BorderLayout.CENTER);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.weightx = 1; g.weighty = 0.38; bg.add(hab, g);

        JButton back = button("VOLTAR", () -> show("home"), 150, 42);
        JButton off = logoffButton(() -> {
            try { DB.updateCurrent(loggedKey, cur[0], cur[1]); } catch (Exception ex) { alert(ex.getMessage()); return; }
            logoff();
        });
        JPanel mid = new JPanel(new FlowLayout(FlowLayout.CENTER)); mid.setOpaque(false); mid.add(back);
        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false);
        bottom.add(mid, BorderLayout.CENTER); bottom.add(off, BorderLayout.EAST);
        g.gridy = 3; g.weighty = 0; g.fill = GridBagConstraints.HORIZONTAL;
        bg.add(bottom, g);
        return bg;
    }

    /** Ajusta HP/PE atual (0 até o total) e salva na hora. */
    void adjust(int[] cur, int idx, int delta, int total, JLabel lbl) {
        int n = Math.max(0, Math.min(total, cur[idx] + delta));
        if (n == cur[idx]) return;
        cur[idx] = n;
        lbl.setText(n + "/" + total);
        try { DB.updateCurrent(loggedKey, cur[0], cur[1]); } catch (Exception e) { alert(e.getMessage()); }
    }

    String rollSkill(Ficha f, Pericia p) {
        Random rnd = new SecureRandom();
        List<Integer> rolls = new ArrayList<>();
        int best = 0;
        for (int i = 0; i < p.maestria(); i++) { int r = rnd.nextInt(20) + 1; rolls.add(r); best = Math.max(best, r); }
        try { DB.logRoll(loggedKey, p.maestria(), 20, rolls.toString(), best + f.np()); } catch (Exception ignored) {}
        return p.nome() + "\nd20 x " + p.maestria() + ": " + rolls + "\nMelhor: " + best + " + NP " + f.np() + " = " + (best + f.np());
    }

    // ---------- rolar dados ----------

    void dicePopup() {
        int[] sidesOpts = {4, 6, 8, 10, 12, 20, 100};
        int[] qty = {1}, si = {5};
        JDialog d = new JDialog(frame, "Rolar dados", true);
        JLabel qLbl = label("1", NEON, 34, Font.BOLD), sLbl = label("d20", NEON, 34, Font.BOLD);
        qLbl.setHorizontalAlignment(SwingConstants.CENTER); sLbl.setHorizontalAlignment(SwingConstants.CENTER);
        JTextArea out = new JTextArea("Escolha e role.", 4, 24);
        out.setEditable(false); out.setLineWrap(true); out.setBackground(FIELD); out.setForeground(TEXT);
        out.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JButton roll = button("ROLAR", () -> {
            int n = qty[0], s = sidesOpts[si[0]], total = 0;
            Random rnd = new SecureRandom();
            List<Integer> rolls = new ArrayList<>();
            for (int i = 0; i < n; i++) { int r = rnd.nextInt(s) + 1; rolls.add(r); total += r; }
            out.setText(n + "d" + s + "\nResultados: " + rolls + "\nTotal: " + total);
            try { if (loggedKey != null) DB.logRoll(loggedKey, n, s, rolls.toString(), total); } catch (Exception ignored) {}
        }, 160, 44);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(5, 12, 8));
        p.setBorder(new CompoundBorder(new LineBorder(LINE, 2), new EmptyBorder(20, 26, 20, 26)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0; g.gridx = 0; g.gridwidth = 3; p.add(label("Rolar dados", NEON, 26, Font.BOLD), g);
        g.gridwidth = 1;
        g.gridy = 1; g.gridx = 0; p.add(arrow(false, () -> { if (qty[0] > 1) qLbl.setText(String.valueOf(--qty[0])); }), g);
        g.gridx = 1; g.weightx = 1; p.add(qLbl, g);
        g.gridx = 2; g.weightx = 0; p.add(arrow(true, () -> { if (qty[0] < 100) qLbl.setText(String.valueOf(++qty[0])); }), g);
        g.gridy = 2; g.gridx = 1; p.add(label("quantidade", TEXT, 12, Font.PLAIN), g);
        g.gridy = 3; g.gridx = 0; p.add(arrow(false, () -> { if (si[0] > 0) sLbl.setText("d" + sidesOpts[--si[0]]); }), g);
        g.gridx = 1; p.add(sLbl, g);
        g.gridx = 2; p.add(arrow(true, () -> { if (si[0] < sidesOpts.length - 1) sLbl.setText("d" + sidesOpts[++si[0]]); }), g);
        g.gridy = 4; g.gridx = 1; p.add(label("lados", TEXT, 12, Font.PLAIN), g);
        g.gridy = 5; g.gridx = 0; g.gridwidth = 3; p.add(new JScrollPane(out), g);
        g.gridy = 6; g.fill = GridBagConstraints.NONE; p.add(roll, g);
        g.gridy = 7; p.add(button("FECHAR", d::dispose, 160, 38), g);
        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(frame);
        d.setVisible(true);
    }

    // ---------- banco ----------

    static class DB {
        static Connection con() throws SQLException {
            Connection c = DriverManager.getConnection(DB_URL);
            try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); }
            return c;
        }

        static void init() throws SQLException {
            try (Connection c = con(); Statement s = c.createStatement()) {
                s.executeUpdate("CREATE TABLE IF NOT EXISTS usuarios(chave TEXT PRIMARY KEY, salt TEXT NOT NULL, hash TEXT NOT NULL)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS personagem(chave TEXT PRIMARY KEY REFERENCES usuarios(chave) ON DELETE CASCADE, nome TEXT NOT NULL, vertente INTEGER NOT NULL CHECK(vertente BETWEEN 1 AND 5))");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS fichas(chave TEXT PRIMARY KEY REFERENCES personagem(chave) ON DELETE CASCADE, c INTEGER NOT NULL, m INTEGER NOT NULL, e INTEGER NOT NULL, v INTEGER NOT NULL)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS stats(chave TEXT PRIMARY KEY REFERENCES personagem(chave) ON DELETE CASCADE, hp INTEGER NOT NULL, qa INTEGER NOT NULL, np INTEGER NOT NULL, pe INTEGER NOT NULL, hp_atual INTEGER, pe_atual INTEGER)");
                // bancos criados antes dessa versão: adiciona as colunas (erro de coluna duplicada é ignorado)
                for (String col : new String[]{"hp_atual", "pe_atual"})
                    try { s.executeUpdate("ALTER TABLE stats ADD COLUMN " + col + " INTEGER"); } catch (SQLException ignored) {}
                s.executeUpdate("CREATE TABLE IF NOT EXISTS habilidades(id INTEGER PRIMARY KEY AUTOINCREMENT, chave TEXT NOT NULL REFERENCES personagem(chave) ON DELETE CASCADE, descricao TEXT NOT NULL, tipo TEXT NOT NULL, custo INTEGER NOT NULL)");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS pericias(id INTEGER PRIMARY KEY AUTOINCREMENT, chave TEXT NOT NULL REFERENCES personagem(chave) ON DELETE CASCADE, nome TEXT NOT NULL, maestria INTEGER NOT NULL CHECK(maestria >= 1))");
                s.executeUpdate("CREATE TABLE IF NOT EXISTS rolagens(id INTEGER PRIMARY KEY AUTOINCREMENT, chave TEXT NOT NULL REFERENCES usuarios(chave) ON DELETE CASCADE, quantidade INTEGER NOT NULL, lados INTEGER NOT NULL, resultados TEXT NOT NULL, total INTEGER NOT NULL)");
            }
        }

        static String passwordKey(String pw) throws Exception {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pw.getBytes(StandardCharsets.UTF_8)));
        }

        static String hash(String pw, byte[] salt) throws Exception {
            PBEKeySpec spec = new PBEKeySpec(pw.toCharArray(), salt, 130000, 256);
            byte[] out = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return HexFormat.of().formatHex(out);
        }

        /** Cria o perfil e devolve a chave (derivada da senha), usada como chave primária do personagem. */
        static String register(String pw) throws Exception {
            String key = passwordKey(pw);
            try (Connection c = con()) {
                try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM usuarios WHERE chave=?")) {
                    p.setString(1, key);
                    try (ResultSet r = p.executeQuery()) { if (r.next()) throw new Exception("Já existe um perfil com essa senha. Escolha outra."); }
                }
                byte[] salt = new byte[16];
                new SecureRandom().nextBytes(salt);
                try (PreparedStatement p = c.prepareStatement("INSERT INTO usuarios(chave,salt,hash) VALUES(?,?,?)")) {
                    p.setString(1, key); p.setString(2, HexFormat.of().formatHex(salt)); p.setString(3, hash(pw, salt)); p.executeUpdate();
                }
            }
            return key;
        }

        /** @return a chave do perfil, ou null se a senha não existir/estiver errada. */
        static String auth(String pw) throws Exception {
            if (pw.isEmpty()) return null;
            String key = passwordKey(pw);
            try (Connection c = con(); PreparedStatement p = c.prepareStatement("SELECT salt,hash FROM usuarios WHERE chave=?")) {
                p.setString(1, key);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) return null;
                    byte[] a = hash(pw, HexFormat.of().parseHex(r.getString(1))).getBytes(StandardCharsets.UTF_8);
                    byte[] b = r.getString(2).getBytes(StandardCharsets.UTF_8);
                    return MessageDigest.isEqual(a, b) ? key : null;
                }
            }
        }

        static boolean hasCharacter(String key) throws SQLException {
            try (Connection c = con(); PreparedStatement p = c.prepareStatement("SELECT 1 FROM personagem WHERE chave=?")) {
                p.setString(1, key);
                try (ResultSet r = p.executeQuery()) { return r.next(); }
            }
        }

        static void save(String key, Ficha f) throws SQLException {
            try (Connection c = con()) {
                c.setAutoCommit(false);
                try {
                    exec(c, "INSERT INTO personagem(chave,nome,vertente) VALUES(?,?,?)", key, f.nome(), f.vertente());
                    exec(c, "INSERT INTO fichas(chave,c,m,e,v) VALUES(?,?,?,?,?)", key, f.c(), f.m(), f.e(), f.v());
                    exec(c, "INSERT INTO stats(chave,hp,qa,np,pe,hp_atual,pe_atual) VALUES(?,?,?,?,?,?,?)", key, f.hp(), f.qa(), f.np(), f.pe(), f.hpAtual(), f.peAtual());
                    for (Habilidade h : f.habilidades())
                        exec(c, "INSERT INTO habilidades(chave,descricao,tipo,custo) VALUES(?,?,?,?)", key, h.descricao(), h.tipo(), h.custo());
                    for (Pericia p : f.pericias())
                        exec(c, "INSERT INTO pericias(chave,nome,maestria) VALUES(?,?,?)", key, p.nome(), p.maestria());
                    c.commit();
                } catch (SQLException e) { c.rollback(); throw e; }
            }
        }

        static void logRoll(String key, int qtd, int lados, String resultados, int total) throws SQLException {
            try (Connection c = con()) { exec(c, "INSERT INTO rolagens(chave,quantidade,lados,resultados,total) VALUES(?,?,?,?,?)", key, qtd, lados, resultados, total); }
        }

        static void updateCurrent(String key, int hpAtual, int peAtual) throws SQLException {
            try (Connection c = con()) { exec(c, "UPDATE stats SET hp_atual=?, pe_atual=? WHERE chave=?", hpAtual, peAtual, key); }
        }

        static void exec(Connection c, String sql, Object... args) throws SQLException {
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
                p.executeUpdate();
            }
        }

        static Ficha load(String key) throws SQLException {
            try (Connection c = con()) {
                String nome; int[] n = new int[11];
                try (PreparedStatement p = c.prepareStatement("SELECT p.nome,p.vertente,f.c,f.m,f.e,f.v,s.hp,s.qa,s.np,s.pe,COALESCE(s.hp_atual,s.hp),COALESCE(s.pe_atual,s.pe) FROM personagem p JOIN fichas f ON f.chave=p.chave JOIN stats s ON s.chave=p.chave WHERE p.chave=?")) {
                    p.setString(1, key);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) return null;
                        nome = r.getString(1);
                        for (int i = 0; i < 11; i++) n[i] = r.getInt(i + 2);
                    }
                }
                List<Habilidade> habs = new ArrayList<>();
                try (PreparedStatement p = c.prepareStatement("SELECT descricao,tipo,custo FROM habilidades WHERE chave=? ORDER BY id")) {
                    p.setString(1, key);
                    try (ResultSet r = p.executeQuery()) { while (r.next()) habs.add(new Habilidade(r.getString(1), r.getString(2), r.getInt(3))); }
                }
                List<Pericia> pers = new ArrayList<>();
                try (PreparedStatement p = c.prepareStatement("SELECT nome,maestria FROM pericias WHERE chave=? ORDER BY id")) {
                    p.setString(1, key);
                    try (ResultSet r = p.executeQuery()) { while (r.next()) pers.add(new Pericia(r.getString(1), r.getInt(2))); }
                }
                return new Ficha(nome, n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], n[8], n[9], n[10], habs, pers);
            }
        }
    }
}
