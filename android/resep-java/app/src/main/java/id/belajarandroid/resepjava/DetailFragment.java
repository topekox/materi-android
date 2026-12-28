package id.belajarandroid.resepjava;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import id.belajarandroid.resepjava.databinding.FragmentDetailBinding;

public class DetailFragment extends Fragment {

    private static final String ARG_ID = "idResep";
    private static final String ARG_NAMA = "namaResep";
    private static final String KUNCI_PORSI = "porsi";

    private int porsi = 1;

    public DetailFragment() {
        super(R.layout.fragment_detail);
    }

    public static Bundle buatArgumen(Resep resep) {
        Bundle argumen = new Bundle();
        argumen.putInt(ARG_ID, resep.id());
        argumen.putString(ARG_NAMA, resep.nama());
        return argumen;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            porsi = savedInstanceState.getInt(KUNCI_PORSI);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentDetailBinding binding = FragmentDetailBinding.bind(view);
        Resep resep = Resep.cari(requireArguments().getInt(ARG_ID));
        tampilkan(binding, resep);

        getParentFragmentManager().setFragmentResultListener(
                PorsiDialog.HASIL, getViewLifecycleOwner(), (kunci, hasil) -> {
                    porsi = PorsiDialog.bacaPorsi(hasil);
                    tampilkan(binding, resep);
                });
        binding.tombolPorsi.setOnClickListener(v -> {
            NavController navigasi = NavHostFragment.findNavController(this);
            if (navigasi.getCurrentDestination().getId() == R.id.detailFragment) {
                navigasi.navigate(R.id.kePorsi, PorsiDialog.buatArgumen(porsi));
            }
        });
    }

    private void tampilkan(FragmentDetailBinding binding, Resep resep) {
        binding.teksPorsi.setText(getString(R.string.untuk_porsi, porsi));
        binding.teksBahan.setText(resep.daftarBahan(porsi));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KUNCI_PORSI, porsi);
    }
}
