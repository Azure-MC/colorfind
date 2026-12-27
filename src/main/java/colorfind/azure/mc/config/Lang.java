package colorfind.azure.mc.config;

import java.util.HashMap;
import java.util.Map;

public final class Lang {
    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> ID = new HashMap<>();

    static {
        // English
        EN.put("color.red", "Red");
        EN.put("color.orange", "Orange");
        EN.put("color.yellow", "Yellow");
        EN.put("color.green", "Green");
        EN.put("color.blue", "Blue");
        EN.put("color.purple", "Purple");
        EN.put("color.white", "White");
        EN.put("color.gray", "Gray");
        EN.put("color.black", "Black");
        EN.put("color.brown", "Brown");
        EN.put("color.pink", "Pink");

        EN.put("config.updated", "§a[ColorFind] §fSetting §e%s §fupdated to §b%s");
        EN.put("lang.updated", "§a[ColorFind] §fLanguage switched to §b%s");
        EN.put("start.spinning", "§e[ColorFind] §fRound %d/%d - Spinning color...");

        EN.put("info.header", "§6§l=== ColorFind Info ===");
        EN.put("info.text",
                "§b§l====| ColorFind Info |====\n"
                + "§fMinecraft §e26.4.1 §f(Fabric)\n\n"
                + "§l§fCommands:\n"
                + " §f/colorfind start [rounds] §7- Start match\n"
                + " §f/colorfind stop §7- Stop match\n"
                + " §f/colorfind lang <en | id> §7- Switch language\n"
                + " §f/colorfind config [key] [value] §7- View/edit settings\n"
                + " §f/colorfind info §7- Show this info");

        EN.put("game.already_running", "§e[ColorFind] §fThe game is still ongoing! Use /colorfind stop");
        EN.put("game.started", "§b[ColorFind] §fGame started for %d rounds.");
        EN.put("game.not_running", "§c[ColorFind] §fNo game is currently running.");
        EN.put("game.stopped", "§c[ColorFind] §fGame stopped. Use /colorfind start [rounds] to start a new game.");

        EN.put("config.header",
                "§b§l===| ColorFind Config |===\n"
                + "§fsidebar: §b%s\n"
                + "§ffirework: §b%s\n"
                + "§fclearInventory: §b%s\n"
                + "§fstarterKit: §b%s\n"
                + "§fdefaultRounds: §b%s\n"
                + "§flang: §b%s\n"
                + "§fnoRepeatItems: §b%s");

        EN.put("game.no_colors", "§c[ColorFind] §fNo colors loaded from items-color.json.");
        EN.put("round.spinning", "§e[ColorFind] §fRound %d/%d - Spinning color...");
        EN.put("hud.rolling", "§7Rolling: %s");
        EN.put("round.find_prompt", "§a[ColorFind] §fGet the item that is %s§f!");
        EN.put("hud.find", "§fFIND: %s §f| Round %d/%d");
        EN.put("item.fallback", "item");
        EN.put("round.point_awarded", "§a[ColorFind] §f%s got §l%s§f (+1 point, total: %d)!");
        EN.put("game.final_header", "§6§l====| Final Score ColorFind |====");
        EN.put("game.no_scores", "§fNo one got a score.");
        EN.put("player.unknown", "Unknown");
        EN.put("game.score_entry", "§e- %s: §a%d points");

        EN.put("config.help",
        "§b§l===| ColorFind Config Help |===\n"
        + "§esidebar §7<true | false> §f- Show/hide total wins leaderboard on the sidebar\n"
        + "§efirework §7<true | false> §f- Spawn celebration fireworks for the match winner\n"
        + "§eclearInventory §7<true | false> §f- Clear player inventory before giving starter kit\n"
        + "§estarterKit §7<true | false> §f- Give Stone Pickaxe, Stone Axe, and 8 Bread\n"
        + "§edefaultRounds §7<1-50> §f- Default rounds used by /colorfind start\n"
        + "§enoRepeatItems §7<true | false> §f- Prevent items used in the previous match from scoring again");

        // Bahasa Indonesia
        ID.put("color.red", "Merah");
        ID.put("color.orange", "Jingga");
        ID.put("color.yellow", "Kuning");
        ID.put("color.green", "Hijau");
        ID.put("color.blue", "Biru");
        ID.put("color.purple", "Ungu");
        ID.put("color.white", "Putih");
        ID.put("color.gray", "Abu-abu");
        ID.put("color.black", "Hitam");
        ID.put("color.brown", "Coklat");
        ID.put("color.pink", "Pink");

        ID.put("config.updated", "§a[ColorFind] §fSetting §e%s §fdiubah menjadi §b%s");
        ID.put("lang.updated", "§a[ColorFind] §fBahasa diubah ke §b%s");
        ID.put("start.spinning", "§e[ColorFind] §fRonde %d/%d - Memilih warna...");

        ID.put("info.header", "§6§l=== Info ColorFind ===");
        ID.put("info.text",
                "§b§l====| Info ColorFind |====\n"
                + "§fMinecraft §e26.4.1 §f(Fabric)\n\n"
                + "§l§fPerintah:\n"
                + " §f/colorfind start [rounds] §7- Mulai match\n"
                + " §f/colorfind stop §7- Hentikan match\n"
                + " §f/colorfind lang <en | id> §7- Ganti bahasa\n"
                + " §f/colorfind config [key] [value] §7- Lihat/ubah setting\n"
                + " §f/colorfind info §7- Tampilkan info ini");

        ID.put("game.already_running", "§e[ColorFind] §fPermainan masih berlangsung! Gunakan /colorfind stop");
        ID.put("game.started", "§b[ColorFind] §fPermainan dimulai untuk %d ronde.");
        ID.put("game.not_running", "§c[ColorFind] §fTidak ada permainan yang sedang berjalan.");
        ID.put("game.stopped", "§c[ColorFind] §fPermainan dihentikan. Gunakan /colorfind start [rounds] untuk mulai lagi.");

        ID.put("config.header",
                "§b§l===| Konfigurasi ColorFind |===\n"
                + "§fsidebar: §b%s\n"
                + "§ffirework: §b%s\n"
                + "§fclearInventory: §b%s\n"
                + "§fstarterKit: §b%s\n"
                + "§fdefaultRounds: §b%s\n"
                + "§flang: §b%s\n"
                + "§fnoRepeatItems: §b%s");

        ID.put("game.no_colors", "§c[ColorFind] §fTidak ada warna yang dimuat dari items-color.json.");
        ID.put("round.spinning", "§e[ColorFind] §fRonde %d/%d - Mengacak warna...");
        ID.put("hud.rolling", "§7Mengacak: %s");
        ID.put("round.find_prompt", "§a[ColorFind] §fDapatkan item berwarna %s§f!");
        ID.put("hud.find", "§fCARI: %s §f| Ronde %d/%d");
        ID.put("item.fallback", "item");
        ID.put("round.point_awarded", "§a[ColorFind] §f%s mendapat §l%s§f (+1 poin, total: %d)!");
        ID.put("game.final_header", "§6§l====| Skor Akhir ColorFind |====");
        ID.put("game.no_scores", "§fTidak ada yang mendapat poin.");
        ID.put("player.unknown", "Tidak Diketahui");
        ID.put("game.score_entry", "§e- %s: §a%d poin");

        ID.put("config.help",
        "§b§l===| Bantuan Konfigurasi ColorFind |===\n"
        + "§esidebar §7<true | false> \n§f- Tampilkan/sembunyikan leaderboard total menang di samping\n"
        + "§efirework §7<true | false> \n§f- Munculkan kembang api untuk pemenang match\n"
        + "§eclearInventory §7<true | false> \n§f- Bersihkan inventory sebelum memberi starter kit\n"
        + "§estarterKit §7<true | false> \n§f- Beri Stone Pickaxe, Stone Axe, dan 8 Roti\n"
        + "§edefaultRounds §7<1-50> \n§f- Jumlah ronde default untuk /colorfind start\n"
        + "§enoRepeatItems §7<true | false> \n§f- Blokir item dari match sebelumnya agar tidak dihitung lagi");
    }

    private Lang() {}

    public static String tr(String key, Object... args) {
        Map<String, String> map = "id".equals(ColorFindConfig.language) ? ID : EN;
        String template = map.getOrDefault(key, EN.getOrDefault(key, key));
        return args.length == 0 ? template : String.format(template, args);
    }
}