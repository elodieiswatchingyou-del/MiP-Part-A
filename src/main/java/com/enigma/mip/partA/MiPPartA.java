package com.enigma.mip.partA;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.ChiseledBookshelf;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class MiPPartA extends JavaPlugin implements Listener, CommandExecutor {
    private final Map<Integer, Location> shelves = new HashMap<>();
    // Maps each visible bookshelf slot to the underlying archive index for the current stage.
    private final Map<Integer, int[]> stageSlotMappings = new HashMap<>();
    private Location refreshButton;
    private Location bindButton;
    private File progressFile;
    private YamlConfiguration progress;

    private static final String[][] TITLES = {
        {"事故记录：管道压力异常报告","设备维护记录：通风滤网","实验记录：气体扩散测试","维修申请：阀门控制面板","环境检测报告：空气质量","值班交接记录"},
        {"维护记录：循环系统启动异常","设备说明：备用风机","实验记录：气流方向观察","内部通知：设备检查安排","维修记录：管道连接件","运行日志：夜间设备噪声"},
        {"供给系统操作记录","药剂库存清单","实验报告：药剂保存条件","设备维护：供给管道","操作人员培训通知","异常报告：储存柜温度"},
        {"实验检测报告：喷洒参数","设备维护记录：压力传感器","实验日志：浓度变化观察","设备说明：备用压力表","一段对话转录","内部通知：检测设备归还"},
        {"紧急处置预案：最终释放确认","安全检查记录：隔离门","设备维护记录：紧急停止装置","值班记录：隔离区域巡查","行政通知：权限调整","系统维护日志：程序待机"}
    };
    private static final String[][] IDS = {
        {"SA-017","MT-031","EX-052","MT-044","EN-008","AD-019"},
        {"MT-067","MT-072","EX-083","AD-026","MT-079","AD-034"},
        {"CH-014","CH-021","EX-091","MT-102","AD-041","CH-029"},
        {"EX-116","MT-118","EX-123","MT-125","TR-023","AD-052"},
        {"SA-031","SA-036","MT-139","SA-043","AD-063","MT-145"}
    };
    private static final String[][] BODIES = {
        {
          "事故发生后，外部进气管道内残留压力持续高于安全标准。此前尝试直接关闭进气阀，导致阀门保护装置启动，操作未能完成。经检查，管道内残余压力是造成阀门无法关闭的主要原因。因此，紧急程序启动后的第一步，应先将管道内的压力释放至安全范围，再进行外部进气阀的关闭操作。",
          "本周完成主通风管道滤网更换。检查结果显示，滤网存在一定程度的灰尘堆积，但未发现结构损坏。更换后通风效率恢复正常。维护人员在下次例行检查时，需重点关注滤网固定装置，避免因长期震动造成松动。",
          "本次测试主要用于观察不同气体在封闭环境中的扩散速度。实验结果表明，气体浓度会受到空间容积、环境温度及持续气流的影响。",
          "外部区域控制面板的部分按键出现响应延迟。初步判断为长期使用造成的接触不良。维修人员已完成线路检查，暂未发现其他异常。建议在下一次维护周期中更换老化按键组件。",
          "检测区域：地下二层东侧走廊。空气质量整体处于正常范围，未发现明显有害气体积聚。本次检测结果仅适用于常规通风状态，不作为紧急隔离程序的判断依据。",
          "夜班期间，东侧管道区域曾短暂出现压力读数波动。维护人员已进行初步检查，未发现持续性异常。相关数据已上传至设备记录系统。下一班人员请留意该区域的压力变化，若再次出现异常，请及时提交维修申请。"
        },
        {
          "近期内部循环系统多次出现启动后运行不稳定的情况。经检查，部分异常与外部空气持续进入有关。外部进气未关闭时，循环系统无法维持预定的内部气流状态。维护部门确认：确保外部进气阀处于关闭状态后，启动内部循环。启动后，需等待运行参数稳定，方可进行后续供给操作。",
          "备用风机用于主循环设备发生故障时提供临时气流支持。设备每月进行一次空载测试，测试期间不得连接其他气体供给设备。若风机出现异常噪声，应立即停止测试并通知维护部门。",
          "本次实验记录了不同风道结构下的气流方向变化。结果显示，气流方向会受到风道阻力和设备运行状态影响。实验结束后，所有测试设备均已恢复至常规待机状态。",
          "本周将对地下设施内的循环设备进行例行检查。请各区域负责人提前整理设备使用记录，并确保检查通道保持畅通。检查期间如需临时停机，请提前联系值班人员。",
          "检查人员发现，内部循环管道的一处连接件存在轻微松动。目前已完成加固处理，并通过常规气密性检测。该问题未对其他设备造成影响。",
          "凌晨时段，内部循环设备运行声音较白天明显。经确认，设备运行参数正常，噪声来自风道结构共振。已将相关情况登记，后续由维护部门统一处理。"
        },
        {
          "内部循环必须先达到稳定状态，供给装置才能正常运行。此外，药剂供给完成前不得启动喷洒程序。必须确认药剂已进入指定管道并完成供给，才能进行下一步操作。",
          "本批次药剂已完成入库登记。库存数量与采购记录一致，包装完整，未发现泄漏或污染。所有药剂均已按照批次编号存放，请勿擅自调换储存位置。",
          "本次实验主要观察不同温度条件下药剂的保存情况。结果显示，长期处于高温环境可能影响药剂稳定性。所有样本已重新封存，后续检测将继续使用相同批次进行对照。",
          "供给管道已完成例行清洁。检查过程中发现少量沉积物，现已清除。管道内部未发现明显破损。设备已恢复待机，等待下一次使用安排。",
          "本周将组织一次药剂设备操作培训。所有相关人员必须完成基础操作考核后，方可申请独立使用设备。培训资料已上传至内部终端，请自行查阅。",
          "三号储存柜曾出现短暂温度偏移。经检查，温控装置已自动恢复正常。所有存放药剂均已重新检测，暂未发现异常。本次事件已记录，建议后续增加温度监测频率。"
        },
        {
          "本次检测针对紧急镇静剂喷洒系统进行参数验证。在模拟隔离环境中，系统达到预期效果时的标准参数如下：目标压力：120 kPa；目标浓度：80%。以上数据已通过多次重复测试确认，作为本批次紧急镇静程序的标准参数。操作人员不得使用其他批次的历史参数替代本次检测结果。",
          "压力传感器已完成校准与精度检查。检测过程中发现，设备在连续运行状态下可能出现轻微读数偏移。建议定期进行人工复核，以确保监测数据可靠。",
          "本次实验记录了不同环境条件下气体浓度的变化情况。在持续气流影响下，检测区域内的浓度读数可能出现波动。实验结束后，所有检测样本均已回收，设备恢复常规状态。",
          "备用压力表用于主传感器故障时进行辅助检测。使用前应确认设备处于完好状态，并检查表盘是否存在明显损坏。该设备仅用于检测，不具备参数调整功能。",
          "研究员 A：听说了吗？上面最近又有新安排了。\n研究员 B：天啊……说实在的，哪次不是新安排？这回他们又要我们改什么东西？\n研究员 A：倒也不是关于我们的事。这里留下来的幸存者已经消耗得差不多了，现在大家都在猜他们已经识破了谎言，不会有人再来避难所了……公司后续好像要派两位高层过来接手。\n研究员 B：两个高层接手？那就是我们又要空降两个领导？我靠……\n研究员 A：听说只要交接完成，我们就都可以撤回去了。回家的第一批人名单还没下来，不过我猜应该快了。\n研究员 B：……哈？那就是两个人？\n（记录中出现短暂笑声，随后通讯结束。）",
          "请各实验组在使用完检测设备后及时归还。近期已有两台便携式检测仪未按规定放回储存柜。如无法确认设备去向，请联系设备管理员。"
        },
        {
          "紧急镇静程序进入最终释放阶段前，必须完成以下确认：外部进气阀已关闭；内部循环系统已稳定运行；药剂供给已完成；压力与浓度均已达到标准；隔离区域已完全封闭。上述条件全部满足后，方可启动最终喷洒程序。任何一项未完成时，系统均不得执行药剂释放。",
          "本周已完成隔离区域门体检查。所有门体均能正常闭合，锁定装置运行正常。检查人员未发现明显结构损坏，相关区域已恢复常规管理状态。",
          "紧急停止装置已完成测试。测试结果显示，装置能够正常切断设备运行指令。请注意，紧急停止装置仅用于处理设备异常，不得作为常规停机方式使用。",
          "本次巡查覆盖地下设施全部指定隔离区域。检查过程中未发现门体损坏或异常开启情况。各区域负责人已确认巡查结果，并完成记录签署。",
          "根据本周安全管理安排，部分区域的操作权限将进行临时调整。未经授权的人员不得进入限制区域，也不得擅自操作相关设备。具体权限变更已同步至控制系统。",
          "紧急喷洒系统已完成近期维护。控制程序、设备连接及状态反馈均通过常规检测。系统目前处于待机状态，未接收到新的运行指令。"
        }
    };

    @Override public void onEnable() {
        saveDefaultConfig();
        progressFile = new File(getDataFolder(), "progress.yml");
        progress = YamlConfiguration.loadConfiguration(progressFile);
        loadShelves();
        loadRefreshButton();
        loadBindButton();
        populateShelf(progress.getInt("stage",1));
        Objects.requireNonNull(getCommand("miparchive")).setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("MiP-Part-A enabled. Configure five bookshelf locations with /miparchive setblock.");
    }

    private Location parseLocation(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String[] p = raw.split(",");
        if (p.length != 4) return null;
        try {
            World w = Bukkit.getWorld(p[0]);
            if (w == null) return null;
            return new Location(w, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
        } catch (NumberFormatException ex) {
            getLogger().warning("Invalid saved block location: " + raw);
            return null;
        }
    }

    private void loadShelves() {
        for (int i=1;i<=5;i++) {
            Location loc = parseLocation(getConfig().getString("shelves."+i));
            if (loc != null) shelves.put(i, loc);
        }
    }

    private void loadRefreshButton() {
        refreshButton = parseLocation(getConfig().getString("refresh-button"));
    }

    private void loadBindButton() {
        bindButton = parseLocation(getConfig().getString("bind-button"));
    }

    private void saveReadSlots(int stage, Collection<Integer> slots) {
        progress.set("read." + stage, new ArrayList<>(slots));
        saveProgress();
    }

    private Set<Integer> getReadSlots(int stage) {
        return new HashSet<>(progress.getIntegerList("read." + stage));
    }

    private void resetReadProgress() {
        for (int i = 1; i <= 5; i++) progress.set("read." + i, new ArrayList<Integer>());
    }

    @EventHandler public void onShelfClick(PlayerInteractEvent e) {
        if(e.getAction()!=Action.RIGHT_CLICK_BLOCK || e.getClickedBlock()==null) return;

        Block clickedBlock = e.getClickedBlock();
        Location clicked = clickedBlock.getLocation();

        // Optional archive-searcher introduction button. It never assigns an exclusive role or gates access.
        if (bindButton != null && bindButton.equals(clicked) && clickedBlock.getType().name().endsWith("_BUTTON")) {
            e.setCancelled(true);
            sendSearcherIntro(e.getPlayer());
            return;
        }

        // The refresh button is a separate physical button bound by /miparchive setrefresh.
        if (refreshButton != null && refreshButton.equals(clicked)
                && clickedBlock.getType().name().endsWith("_BUTTON")) {
            refreshToNextStage(e.getPlayer());
            return;
        }

        int current=progress.getInt("stage",1);
        if(current<1 || current>5) return;
        Location loc=shelves.get(current);
        if(loc==null || !loc.equals(clicked)) return;
        if(!(clickedBlock.getState() instanceof ChiseledBookshelf shelf)) return;
        e.setCancelled(true);
        if(e.getInteractionPoint()==null) return;
        int slot=shelf.getSlot(e.getInteractionPoint().toVector().subtract(clicked.toVector()));
        if(slot<0 || slot>5) return;
        openArchive(e.getPlayer(),current,slot);
    }

    private void populateShelf(int stage) {
        if(stage<1 || stage>5) return;
        Location loc=shelves.get(stage);
        if(loc==null || !(loc.getBlock().getState() instanceof ChiseledBookshelf shelf)) {
            getLogger().warning("第 " + stage + " 组书架未绑定或方块不可用。");
            return;
        }

        // Randomize all six archive documents across the six visible bookshelf slots.
        List<Integer> archiveOrder = new ArrayList<>();
        for (int i = 0; i < 6; i++) archiveOrder.add(i);
        Collections.shuffle(archiveOrder);
        int[] slotToArchive = new int[6];
        for (int slot = 0; slot < 6; slot++) {
            int archiveIndex = archiveOrder.get(slot);
            slotToArchive[slot] = archiveIndex;
            ItemStack item = new ItemStack(Material.BOOK);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.WHITE + TITLES[stage - 1][archiveIndex]);
                meta.setLore(Collections.singletonList(ChatColor.GRAY + "档案编号：" + IDS[stage - 1][archiveIndex]));
                item.setItemMeta(meta);
            }
            shelf.getInventory().setItem(slot, item);
        }
        stageSlotMappings.put(stage, slotToArchive);
        shelf.update(true,false);
        loc.getWorld().getBlockAt(loc).getState().update(true,false);
    }

    private void openArchive(Player p,int stage,int slot) {
        int idx = stage - 1;
        int[] slotToArchive = stageSlotMappings.get(stage);
        int archiveIndex = (slotToArchive != null && slot < slotToArchive.length) ? slotToArchive[slot] : slot;
        ItemStack book=new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta=(BookMeta)book.getItemMeta();
        meta.setTitle(TITLES[idx][archiveIndex]);
        meta.setAuthor("利维坦档案管理部");
        meta.addPage("档案编号："+IDS[idx][slot]+"\n\n"+BODIES[idx][slot]);
        book.setItemMeta(meta);
        p.openBook(book);

        Set<Integer> read = getReadSlots(stage);
        if (read.add(archiveIndex)) {
            saveReadSlots(stage, read);
            p.sendMessage(ChatColor.GRAY+"[档案系统] 已记录查阅档案 " + (read.size()) + "/6。");
        }
        if (read.size() == 6) {
            p.sendMessage(ChatColor.GREEN+"[档案系统] 本组六份档案均已查阅。按下指定刷新按钮以调取下一组资料。");
        }
    }

    private void sendSearcherIntro(Player p) {
        p.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "档案查询者");
        p.sendMessage(ChatColor.GREEN + "身份绑定成功，你已登记为档案查询者。");
        p.sendMessage("你的职责是查阅研究档案，从中寻找系统操作所需的信息，并将正确的操作顺序告知操作员。");
        p.sendMessage("右键点击前方的雕纹书架，开始查阅档案。在看完一组档案并找到可用的信息后，点击右下按钮切换下一组。");
    }

    private void refreshToNextStage(Player p) {
        int stage = progress.getInt("stage", 1);
        if (stage < 1 || stage > 5) {
            p.sendMessage(ChatColor.GREEN+"[档案系统] 全部档案检索完成。");
            return;
        }

        Set<Integer> read = getReadSlots(stage);
        if (read.size() < 6) {
            p.sendMessage(ChatColor.RED+"[档案系统] 尚有 " + (6-read.size()) + " 份档案未查阅，暂不能刷新。");
            return;
        }

        int nextStage = stage + 1;
        progress.set("stage", nextStage);
        saveProgress();

        if (nextStage <= 5) {
            populateShelf(nextStage);
            p.sendMessage(ChatColor.GREEN+"[档案系统] 已调取第 " + nextStage + " 组资料。书架内容已更新。");
        } else {
            p.sendMessage(ChatColor.GREEN+"[档案系统] 五组档案均已完成检索。");
        }
    }

    private void saveProgress() { try { progress.save(progressFile); } catch(IOException ex) { getLogger().severe("Could not save progress: "+ex.getMessage()); } }

    @Override public boolean onCommand(CommandSender s,Command c,String label,String[] a) {
        if (a.length==0) return false;
        switch(a[0].toLowerCase(Locale.ROOT)) {
            case "setblock" -> {
                if (!(s instanceof Player p) || a.length!=2) { s.sendMessage("用法：/miparchive setblock <阶段1-5>（站在对应雕纹书架旁执行）"); return true; }
                int stage=Integer.parseInt(a[1]);
                if(stage<1||stage>5) { s.sendMessage("阶段必须为 1-5。"); return true; }
                Block target=p.getTargetBlockExact(6);
                if(target==null || target.getType()!=Material.CHISELED_BOOKSHELF) {
                    s.sendMessage(ChatColor.RED+"请先看向一个雕纹书架，再执行命令。");
                    return true;
                }
                Location l=target.getLocation();
                getConfig().set("shelves."+stage,l.getWorld().getName()+","+l.getBlockX()+","+l.getBlockY()+","+l.getBlockZ());
                saveConfig(); shelves.put(stage,l);
                if(progress.getInt("stage",1)==stage) populateShelf(stage);
                s.sendMessage(ChatColor.GREEN+"已绑定第 "+stage+" 组雕纹书架坐标："+l);
            }
            case "setbindsearcher" -> {
                if (!(s instanceof Player p)) { s.sendMessage("该命令只能由玩家执行。"); return true; }
                Block target = p.getTargetBlockExact(6);
                if (target == null || !target.getType().name().endsWith("_BUTTON")) {
                    p.sendMessage(ChatColor.RED+"请看向一个实体按钮，再执行 /miparchive setbindsearcher。");
                    return true;
                }
                bindButton = target.getLocation();
                getConfig().set("bind-button", bindButton.getWorld().getName()+","+bindButton.getBlockX()+","+bindButton.getBlockY()+","+bindButton.getBlockZ());
                saveConfig();
                p.sendMessage(ChatColor.GREEN+"已绑定档案查询者身份介绍按钮。此按钮为可选提示，不会限制任何玩家查阅档案。");
            }
            case "setrefresh" -> {
                if (!(s instanceof Player p)) { s.sendMessage("该命令只能由玩家执行。"); return true; }
                Block target = p.getTargetBlockExact(6);
                if (target == null || !target.getType().name().endsWith("_BUTTON")) {
                    p.sendMessage(ChatColor.RED+"请看向一个实体按钮，再执行 /miparchive setrefresh。");
                    return true;
                }
                refreshButton = target.getLocation();
                getConfig().set("refresh-button", refreshButton.getWorld().getName()+","+refreshButton.getBlockX()+","+refreshButton.getBlockY()+","+refreshButton.getBlockZ());
                saveConfig();
                p.sendMessage(ChatColor.GREEN+"已绑定档案刷新按钮。每组六份档案全部查阅后，按下此按钮即可刷新。");
            }
            case "start" -> {
                progress.set("stage",1);
                resetReadProgress();
                saveProgress();
                populateShelf(1);
                s.sendMessage("档案检索已重置为第一组；六份档案已重新填入书架。");
            }
            case "reset" -> {
                progress.set("stage",1);
                resetReadProgress();
                saveProgress();
                populateShelf(1);
                s.sendMessage("档案进度已重置为第一组。");
            }
            case "status" -> {
                int stage = progress.getInt("stage",1);
                if (stage > 5) {
                    s.sendMessage("档案检索已全部完成；已绑定书架："+shelves.size()+"；刷新按钮："+(refreshButton==null?"未绑定":"已绑定"));
                } else {
                    s.sendMessage("当前档案阶段："+stage+"/5；已查阅："+getReadSlots(stage).size()+"/6；已绑定书架："+shelves.size()+"；刷新按钮："+(refreshButton==null?"未绑定":"已绑定"));
                }
            }
            case "reload" -> { reloadConfig(); shelves.clear(); loadShelves(); loadRefreshButton(); loadBindButton(); populateShelf(progress.getInt("stage",1)); s.sendMessage("配置已重载。"); }
            default -> { return false; }
        }
        return true;
    }
}