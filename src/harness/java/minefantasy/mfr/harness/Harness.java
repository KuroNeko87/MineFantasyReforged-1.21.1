/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port) - verification harness (development only, never released)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.harness;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.DistExecutor;
import net.neoforged.fml.common.Mod;

/**
 * Verification harness (V3, V4, V10 of tools/verify/verify-mfr.ps1). Inert unless the JVM is started with
 * -Dmfr.harness.role=server|client; -Dmfr.harness.out names the results file.
 */
@Mod(Harness.MOD_ID)
public final class Harness {

	public static final String MOD_ID = "mfr_testharness";

	public Harness()
	{
		String role = System.getProperty("mfr.harness.role", "");
		String out = System.getProperty("mfr.harness.out");
		if (role.isEmpty())
			return;
		HarnessLog.open(out);
		if (role.equals("server"))
			NeoForge.EVENT_BUS.register(ServerHarness.class);
		else if (role.equals("client"))
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NeoForge.EVENT_BUS.register(ClientHarness.class));
	}
}
