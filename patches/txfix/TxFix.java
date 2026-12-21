package mekanism.common.util;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * Patch helper: the Fabric port opened an outer transaction in many places, which throws
 * "An outer transaction is already active on this thread" when another mod (or an earlier code path) still has one open.
 * Open a nested transaction in that case instead of crashing.
 */
public final class TxFix {
    private TxFix() {}

    public static Transaction open() {
        TransactionContext current = Transaction.getCurrentUnsafe();
        return current != null ? Transaction.openNested(current) : Transaction.openOuter();
    }
}
