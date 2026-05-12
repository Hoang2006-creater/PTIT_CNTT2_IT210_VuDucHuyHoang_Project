package com.re.project_java_web.service.Admin;

import com.re.project_java_web.model.entity.Medicine;
import com.re.project_java_web.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine getMedicineById(int id) {
        return medicineRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thuốc có ID: "+ id));
    }

    public void saveMedicine(Medicine medicine) {
        if (medicine.getId() == null) {
            Optional<Medicine> optional = medicineRepository.findByNameAndPrice(
                    medicine.getName().trim(),
                    medicine.getPrice()
            );

            if (optional.isPresent()) {
                Medicine oldMedicine = optional.get();

                int newStock = oldMedicine.getStock() + medicine.getStock();
                oldMedicine.setStock(newStock);

                medicineRepository.save(oldMedicine);
            } else {
                medicine.setName(medicine.getName().trim());
                medicineRepository.save(medicine);
            }
        } else {
            medicine.setName(medicine.getName().trim());
            medicineRepository.save(medicine);
        }
    }
    public void deleteMedicine(int id) {
        medicineRepository.deleteById(id);
    }
}