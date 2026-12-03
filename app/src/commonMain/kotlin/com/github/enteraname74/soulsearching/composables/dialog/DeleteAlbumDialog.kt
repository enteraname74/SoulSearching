package com.github.enteraname74.soulsearching.composables.dialog

import androidx.compose.runtime.Composable
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.delete
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.delete_album_dialog_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_delete_filled
import com.github.enteraname74.soulsearching.coreui.dialog.DialogButtonSpec
import com.github.enteraname74.soulsearching.coreui.dialog.SoulAlertDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec

class DeleteAlbumDialog(
    private val onDelete: () -> Unit,
    private val onClose: () -> Unit,
) : SoulDialog {

    @Composable
    override fun Dialog() {
        SoulAlertDialog(
            confirmButtonSpec = DialogButtonSpec.delete(onDelete),
            dismissButtonSpec = DialogButtonSpec.cancel(onClose),
            title = CoreRes.string.delete_album_dialog_title.toTextSpec(),
            icon = {
                SoulIcon(
                    icon = CoreRes.drawable.ic_delete_filled,
                    contentDescription = CoreRes.string.delete.toTextSpec().string,
                )
            }
        )
    }
}
