package id.belajarandroid.resep

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class ResepViewModelTest {
    @Test
    fun favoritKembaliDariSimpanan() {
        val simpanan = SavedStateHandle()
        ResepViewModel(simpanan).ubahFavorit(3)

        assertEquals(setOf(3), ResepViewModel(simpanan).favorit.value)
    }

    @Test
    fun menekanDuaKaliMembatalkanFavorit() {
        val viewModel = ResepViewModel(SavedStateHandle())
        viewModel.ubahFavorit(3)
        viewModel.ubahFavorit(3)

        assertEquals(emptySet<Int>(), viewModel.favorit.value)
    }
}
