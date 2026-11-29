package com.miyabi.companions.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Modèle placeholder du compagnon : six boîtes, proportions chibi.
 *
 * <p>
 * Repère du modèle : 1 unité = 1/16 de bloc, Y croît vers le bas, les pieds reposent sur
 * {@code y = 24} (repère attendu par {@code RendererLivingEntity}, qui translate de -24 unités).
 * Le modèle mesure 20 unités de haut, dont 8 pour la tête (40 %), et il est réduit à 0,75
 * par le rendu : hauteur finale 0,9375 bloc.
 * </p>
 *
 * <p>
 * Les UV suivent la disposition standard des boîtes Minecraft dans une texture 64 × 32 :
 * tête (0,0), torse (32,0), bras (32,10), jambe (44,10).
 * </p>
 */
@SideOnly(Side.CLIENT)
public class ModelCompanion extends ModelBase {

    /** Largeur de la texture de référence. */
    public static final int TEXTURE_WIDTH = 64;

    /** Hauteur de la texture de référence. */
    public static final int TEXTURE_HEIGHT = 32;

    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public ModelCompanion() {
        this.textureWidth = TEXTURE_WIDTH;
        this.textureHeight = TEXTURE_HEIGHT;

        // Tête : cube de 8 unités, pivot à la nuque (y = 12), donc de y = 4 à y = 12.
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        this.head.setRotationPoint(0.0F, 12.0F, 0.0F);

        // Torse : 8 × 6 × 4, de y = 12 à y = 18, pivot en haut.
        this.body = new ModelRenderer(this, 32, 0);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 6, 4);
        this.body.setRotationPoint(0.0F, 12.0F, 0.0F);

        // Bras : 3 × 6 × 3, pivot à l'épaule (y = 13), de y = 13 à y = 19.
        this.rightArm = new ModelRenderer(this, 32, 10);
        this.rightArm.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.rightArm.setRotationPoint(-5.0F, 13.0F, 0.0F);

        this.leftArm = new ModelRenderer(this, 32, 10);
        this.leftArm.mirror = true;
        this.leftArm.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.leftArm.setRotationPoint(5.0F, 13.0F, 0.0F);

        // Jambes : 3 × 6 × 3, pivot à la hanche (y = 18), de y = 18 à y = 24 (pieds).
        this.rightLeg = new ModelRenderer(this, 44, 10);
        this.rightLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.rightLeg.setRotationPoint(-2.0F, 18.0F, 0.0F);

        this.leftLeg = new ModelRenderer(this, 44, 10);
        this.leftLeg.mirror = true;
        this.leftLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3);
        this.leftLeg.setRotationPoint(2.0F, 18.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

        this.head.render(scale);
        this.body.render(scale);
        this.rightArm.render(scale);
        this.leftArm.render(scale);
        this.rightLeg.render(scale);
        this.leftLeg.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale, Entity entity) {
        // Tête : suit le regard, dans les limites fournies par le rendu vanilla.
        this.head.rotateAngleY = netHeadYaw / (180F / (float) Math.PI);
        this.head.rotateAngleX = headPitch / (180F / (float) Math.PI);

        // Locomotion : bras et jambes en opposition de phase, amplitude proportionnelle au mouvement.
        this.rightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F
            * limbSwingAmount
            * 0.5F;
        this.leftArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
        this.rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
    }
}
