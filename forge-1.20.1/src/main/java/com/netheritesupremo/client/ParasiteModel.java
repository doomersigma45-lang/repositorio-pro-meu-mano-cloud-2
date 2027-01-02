package com.netheritesupremo.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.netheritesupremo.bounty.BountyHunter;
import com.netheritesupremo.ufo.Ufo;
import net.minecraft.world.entity.Mob;

/**
 * Modelo dos parasitas (1.96.0): as partes, caixas e animacoes vem de assets/netheritesupremo/parasite_models/NOME.json
 * (gerado por tools/gerar_parasitas_modelos.py; feito por IA). Animacoes: look (cabeca), swing (passo), sway (balanco), aggro (ataque).
 */
public class ParasiteModel<T extends Mob> extends EntityModel<T> {
    private static final float DEG = 0.017453292F;
    private static final Map<String, Spec> SPECS = new HashMap<>();

    /** Uma animacao de uma parte. */
    static final class Anim {
        String type = "";
        int axis;
        float a;
        float b;
        float c;
    }

    static final class PartSpec {
        String name;
        String parent;
        float[] pose = new float[6];
        List<float[]> boxes = new ArrayList<>();
        List<Anim> anims = new ArrayList<>();
    }

    public static final class Spec {
        int w;
        int h;
        public float scale = 1.0F;
        public float shadow = 0.6F;
        List<PartSpec> parts = new ArrayList<>();
    }

    private static final class Node {
        ModelPart part;
        float rx;
        float ry;
        float rz;
        boolean cage;
        boolean carry;
        List<Anim> anims;
    }

    private final ModelPart root;
    private final List<Node> nodes = new ArrayList<>();

    public ParasiteModel(ModelPart root, Spec spec) {
        this.root = root;
        Map<String, ModelPart> byName = new HashMap<>();
        for (PartSpec ps : spec.parts) {
            ModelPart parent = ps.parent == null ? root : byName.get(ps.parent);
            ModelPart part = parent.getChild(ps.name);
            byName.put(ps.name, part);
            Node n = new Node();
            n.part = part;
            n.rx = ps.pose[3];
            n.ry = ps.pose[4];
            n.rz = ps.pose[5];
            n.anims = ps.anims;
            n.cage = ps.name.startsWith("cage");
            n.carry = ps.name.startsWith("carry");
            this.nodes.add(n);
        }
    }

    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "parasite_" + name), "main");
    }

    private static JsonElement read(String file) {
        try (InputStream in = ParasiteModel.class.getResourceAsStream("/assets/" + NetheriteSupremo.MODID + "/parasite_models/" + file)) {
            if (in == null) {
                throw new IllegalStateException("modelo de parasita ausente: " + file);
            }
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static List<String> names() {
        List<String> out = new ArrayList<>();
        for (String file : new String[] {"_index.json", "_index_ufo.json", "_index_bounty.json"}) {
            for (JsonElement e : read(file).getAsJsonArray()) {
                out.add(e.getAsString());
            }
        }
        return out;
    }

    public static synchronized Spec spec(String name) {
        Spec cached = SPECS.get(name);
        if (cached != null) {
            return cached;
        }
        JsonObject o = read(name + ".json").getAsJsonObject();
        Spec s = new Spec();
        s.w = o.get("w").getAsInt();
        s.h = o.get("h").getAsInt();
        s.scale = o.get("scale").getAsFloat();
        s.shadow = o.get("shadow").getAsFloat();
        for (JsonElement pe : o.getAsJsonArray("parts")) {
            JsonObject po = pe.getAsJsonObject();
            PartSpec ps = new PartSpec();
            ps.name = po.get("n").getAsString();
            ps.parent = po.get("p").isJsonNull() ? null : po.get("p").getAsString();
            JsonArray pose = po.getAsJsonArray("pose");
            for (int i = 0; i < 6; i++) {
                ps.pose[i] = pose.get(i).getAsFloat();
            }
            for (JsonElement be : po.getAsJsonArray("boxes")) {
                JsonArray ba = be.getAsJsonArray();
                float[] b = new float[8];
                for (int i = 0; i < 8; i++) {
                    b[i] = ba.get(i).getAsFloat();
                }
                ps.boxes.add(b);
            }
            for (JsonElement ae : po.getAsJsonArray("anim")) {
                JsonArray aa = ae.getAsJsonArray();
                Anim an = new Anim();
                an.type = aa.get(0).getAsString();
                if (aa.size() > 1) {
                    String ax = aa.get(1).getAsString();
                    an.axis = "x".equals(ax) ? 0 : ("y".equals(ax) ? 1 : 2);
                }
                an.a = aa.size() > 2 ? aa.get(2).getAsFloat() : 0.0F;
                an.b = aa.size() > 3 ? aa.get(3).getAsFloat() : 0.0F;
                an.c = aa.size() > 4 ? aa.get(4).getAsFloat() : 0.0F;
                ps.anims.add(an);
            }
            s.parts.add(ps);
        }
        SPECS.put(name, s);
        return s;
    }

    public static LayerDefinition createLayer(String name) {
        Spec spec = spec(name);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        Map<String, PartDefinition> defs = new HashMap<>();
        for (PartSpec ps : spec.parts) {
            CubeListBuilder cb = CubeListBuilder.create();
            for (float[] b : ps.boxes) {
                cb.texOffs((int) b[0], (int) b[1]).addBox(b[2], b[3], b[4], b[5], b[6], b[7]);
            }
            PartDefinition parent = ps.parent == null ? rootDef : defs.get(ps.parent);
            defs.put(ps.name, parent.addOrReplaceChild(ps.name, cb,
                    PartPose.offsetAndRotation(ps.pose[0], ps.pose[1], ps.pose[2], ps.pose[3], ps.pose[4], ps.pose[5])));
        }
        return LayerDefinition.create(mesh, spec.w, spec.h);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean aggro = entity.isAggressive();
        boolean cageOn = entity instanceof Ufo ufo && ufo.isCaging();
        boolean carrying = entity instanceof BountyHunter bh && bh.isCarrying();
        float[] r = new float[3];
        for (Node n : this.nodes) {
            if (n.cage) {
                n.part.visible = cageOn;
            }
            if (n.carry) {
                n.part.visible = carrying;
            }
            r[0] = n.rx;
            r[1] = n.ry;
            r[2] = n.rz;
            for (Anim a : n.anims) {
                switch (a.type) {
                    case "look" -> {
                        r[1] += Mth.clamp(netHeadYaw, -70.0F, 70.0F) * DEG * 0.7F;
                        r[0] += Mth.clamp(headPitch, -45.0F, 45.0F) * DEG * 0.7F;
                    }
                    case "swing" -> r[a.axis] += Mth.cos(limbSwing * a.b + a.c) * a.a * limbSwingAmount;
                    case "sway" -> r[a.axis] += Mth.sin(age * a.b + a.c) * a.a;
                    case "spin" -> r[a.axis] += age * a.a;
                    case "carry" -> {
                        if (carrying) {
                            r[a.axis] += a.a;
                        }
                    }
                    case "aggro" -> {
                        if (aggro) {
                            r[a.axis] += a.a;
                        }
                    }
                    default -> {
                    }
                }
            }
            n.part.xRot = r[0];
            n.part.yRot = r[1];
            n.part.zRot = r[2];
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
