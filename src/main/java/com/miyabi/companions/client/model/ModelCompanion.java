package com.miyabi.companions.client.model;

import net.minecraft.util.ResourceLocation;

import com.miyabi.companions.entity.EntityCompanion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

/**
 * Modèle GeckoLib du compagnon : version <b>placeholder</b> en attendant le modèle Blockbench définitif.
 *
 * <p>
 * La géométrie n'est pas écrite en Java : elle est lue dans
 * {@code assets/miyabicompanions/geo/entity/companion.geo.json} (format Bedrock {@code 1.12.0}). Les six
 * cubes, leurs UV et leur hiérarchie d'os reproduisent exactement l'ancien modèle {@code ModelBase} :
 * même silhouette, même texture 64 × 32, donc aucun changement visuel n'est attendu de cette bascule.
 * </p>
 *
 * <p>
 * <b>Remplacer le placeholder</b> ne demande aucune modification de cette classe : il suffit d'écraser les
 * trois fichiers d'assets (géométrie, animations, texture) en gardant les mêmes chemins et, si besoin,
 * les mêmes noms d'os ({@code root}, {@code body}, {@code head}, {@code arm_left}, {@code arm_right},
 * {@code leg_left}, {@code leg_right}).
 * </p>
 *
 * <p>
 * Classe strictement cliente : {@link AnimatedGeoModel} et {@code GeoEntityRenderer} ne doivent jamais être
 * chargés sur un serveur dédié. Elle n'est référencée que par {@code RenderCompanion}, enregistré par
 * {@code ClientProxy}.
 * </p>
 */
@SideOnly(Side.CLIENT)
public class ModelCompanion extends AnimatedGeoModel<EntityCompanion> {

    /** Géométrie Bedrock : six cubes, une unité = 1/16 de bloc, pieds à y = 0. */
    private static final ResourceLocation MODEL = new ResourceLocation(
        "miyabicompanions",
        "geo/entity/companion.geo.json");

    /** Texture 64 × 32 déjà utilisée par l'ancien modèle Java ; les UV n'ont pas changé. */
    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "miyabicompanions",
        "textures/entity/companion.png");

    /** Animations {@code idle} et {@code walk}, en secondes et en degrés (format Bedrock 1.8.0). */
    private static final ResourceLocation ANIMATIONS = new ResourceLocation(
        "miyabicompanions",
        "animations/entity/companion.animation.json");

    /** Nom de l'os de tête, tel qu'écrit dans la géométrie et suivi par le regard. */
    private static final String HEAD_BONE = "head";

    @Override
    public ResourceLocation getModelLocation(EntityCompanion entity) {
        // Même fichier pour toutes les variantes : la variante changera la texture, pas la géométrie.
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityCompanion entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationFileLocation(EntityCompanion entity) {
        return ANIMATIONS;
    }

    /**
     * Applique le suivi du regard sur l'os {@code head}, après que GeckoLib a posé les animations.
     *
     * <p>
     * L'ancien modèle Java orientait la tête dans {@code setRotationAngles} ; GeckoLib ne le fait pas
     * tout seul, car ses os ne sont pilotés que par les fichiers d'animation. On reprend donc la valeur
     * fournie par le rendu ({@link EntityModelData#netHeadYaw} et {@link EntityModelData#headPitch}, en
     * degrés) et on l'écrit en radians, unité attendue par {@code GeoBone}.
     * </p>
     *
     * <p>
     * Écrit après {@code super} : la rotation n'est donc pas écrasée par le tick des animations. Les
     * fichiers JSON n'animent volontairement pas {@code head} pour ne pas entrer en conflit.
     * </p>
     */
    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void setLivingAnimations(EntityCompanion entity, Integer uniqueId, AnimationEvent event) {
        super.setLivingAnimations(entity, uniqueId, event);

        if (event == null) {
            return;
        }
        IBone head = this.getAnimationProcessor()
            .getBone(HEAD_BONE);
        if (head == null) {
            return;
        }

        // La méthode de la superclasse est déclarée avec un AnimationEvent brut : la liste renvoyée
        // l'est aussi. On la parcourt donc en Object et on filtre par type, sans cast non vérifié.
        for (Object datum : event.getExtraDataOfType(EntityModelData.class)) {
            if (datum instanceof EntityModelData) {
                EntityModelData modelData = (EntityModelData) datum;
                head.setRotationY((float) Math.toRadians(modelData.netHeadYaw));
                head.setRotationX((float) Math.toRadians(modelData.headPitch));
                return;
            }
        }
    }
}
