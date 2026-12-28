package id.belajarandroid.resepjava;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import id.belajarandroid.resepjava.databinding.FragmentDaftarBinding;

public class DaftarFragment extends Fragment {

    public DaftarFragment() {
        super(R.layout.fragment_daftar);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentDaftarBinding binding = FragmentDaftarBinding.bind(view);
        binding.daftarResep.setAdapter(new ResepAdapter(this::buka));
    }

    private void buka(Resep resep) {
        NavController navigasi = NavHostFragment.findNavController(this);
        // Ketukan kedua yang terlalu cepat datang saat layar tujuan sudah terbuka.
        if (navigasi.getCurrentDestination().getId() == R.id.daftarFragment) {
            navigasi.navigate(R.id.keDetail, DetailFragment.buatArgumen(resep));
        }
    }
}
