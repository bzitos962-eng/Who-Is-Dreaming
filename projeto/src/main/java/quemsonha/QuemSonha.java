package quemsonha;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/** Quem Esta Sonhando?: um dia comum com o cachorro, dentro da lembranca de alguem. */
public class QuemSonha implements ModInitializer {
	public static final String ID = "quemsonha", MUNDO = "Quem Está Sonhando";
	private static final ResourceKey<DimensionType> BAIRRO = ResourceKey.create(Registries.DIMENSION_TYPE, id("bairro"));

	@Override
	public void onInitialize() {
		Coisas.registrar();
		Rede.registrar();
		Historia.registrar();
	}

	public static ResourceLocation id(String nome) {
		return ResourceLocation.fromNamespaceAndPath(ID, nome);
	}

	/** o mod so age no mundo da historia */
	public static boolean aqui(Level m) {
		return m != null && m.dimensionTypeRegistration().is(BAIRRO);
	}
}
