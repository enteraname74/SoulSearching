package com.github.enteraname74.soulsearching.composables.dialog

import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.*
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import androidx.compose.runtime.Composable
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_delete_filled
import com.github.enteraname74.soulsearching.coreui.dialog.DialogButtonSpec
import com.github.enteraname74.soulsearching.coreui.dialog.SoulAlertDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon

class DeleteMusicsDialog(
    private val onDelete: () -> Unit,
    private val onClose: () -> Unit,
    private val title: SoulTextSpec,
    private val text: SoulTextSpec,
) : SoulDialog {

    @Composable
    override fun Dialog() {
        SoulAlertDialog(
            title = title,
            text = text,
            confirmButtonSpec = DialogButtonSpec.delete(onDelete),
            dismissButtonSpec = DialogButtonSpec.cancel(onClose),
            icon = {
                SoulIcon(
                    icon = CoreRes.drawable.ic_delete_filled,
                    contentDescription = CoreRes.string.delete.toTextSpec().string,
                )
            }
        )
    }
}
