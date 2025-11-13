package com.yanzakharevsky.courseproject.web.controllers;

import com.yanzakharevsky.courseproject.web.models.BrandAutoPart;
import com.yanzakharevsky.courseproject.web.models.Vehicle;
import com.yanzakharevsky.courseproject.web.models.enums.EngineType;
import com.yanzakharevsky.courseproject.web.repository.BrandAutoPartRepository;
import com.yanzakharevsky.courseproject.web.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/vehicle_brand")
public class VehicleBrandController  {

    private final VehicleRepository vehicleRepository;
    private final BrandAutoPartRepository brandAutoPartRepository;

    @Autowired

    public VehicleBrandController(VehicleRepository vehicleRepository, BrandAutoPartRepository brandAutoPartRepository) {
        this.vehicleRepository = vehicleRepository;
        this.brandAutoPartRepository = brandAutoPartRepository;
    }

    @GetMapping
    public String getVehiclesAndBrands(Model model) {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        List<BrandAutoPart> brandAutoParts = brandAutoPartRepository.findAll();
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("brandAutoParts", brandAutoParts);

        if (!model.containsAttribute("successMessage")) {
            model.addAttribute("successMessage", "");
        }
        if (!model.containsAttribute("errorMessage")) {
            model.addAttribute("errorMessage", "");
        }

        return "vehicle_brand";
    }

    @PostMapping("/brands/add")
    public String addBrand(@RequestParam String brandName, @RequestParam String logotype, RedirectAttributes redirectAttributes) {
        if (brandName != null && !brandName.trim().isEmpty()) {
            if(logotype != null && !logotype.trim().isEmpty()) {
                BrandAutoPart newBrand = new BrandAutoPart();
                newBrand.setName(brandName);
                newBrand.setLogotype(logotype);
                brandAutoPartRepository.save(newBrand);
                redirectAttributes.addFlashAttribute("successMessage", "Бренд успешно добавлен");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Ссылка на логотип не может быть пустой");
            }
        }
        else{
            redirectAttributes.addFlashAttribute("errorMessage", "Название бренда не может быть пустым");
        }
        return "redirect:/vehicle_brand";
    }

    @PostMapping("/vehicle/add")
    public String addVehicle(@RequestParam String make
            ,@RequestParam String carModel
            ,@RequestParam EngineType engineType
            ,@RequestParam String vin
            , RedirectAttributes redirectAttributes) {
        if(make != null && !make.trim().isEmpty()) {
            if(carModel != null && !carModel.trim().isEmpty()) {
                if(engineType != null) {
                    if(vin != null && !vin.trim().isEmpty()) {
                        Vehicle vehicle = new Vehicle();
                        vehicle.setMake(make);
                        vehicle.setModel(carModel);
                        vehicle.setEngineType(engineType);
                        vehicle.setVin(vin);
                        vehicleRepository.save(vehicle);
                        redirectAttributes.addFlashAttribute("successMessage", "Автомобиль успешно добавлен");
                    }else{
                        redirectAttributes.addFlashAttribute("errorMessage", "Необходимо заполнить vin-номер");}
                }else{
                    redirectAttributes.addFlashAttribute("errorMessage", "Необходимо выбрать тип двигателя");}
            } else{
                redirectAttributes.addFlashAttribute("errorMessage", "Необходимо заполнить модель авто");}
        }else{
            redirectAttributes.addFlashAttribute("errorMessage", "Необходимо заполнить марку авто");}
        return "redirect:/vehicle_brand";
    }

    @PostMapping("/brands/delete")
    public String deleteBrand(@RequestParam long brandId, RedirectAttributes redirectAttributes) {
        if (brandAutoPartRepository.existsById(brandId)) {
            brandAutoPartRepository.deleteById(brandId);
            redirectAttributes.addFlashAttribute("successMessage", "Бренд успешно удален");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Бренд не найден");
        }
        return "redirect:/vehicle_brand";
    }

    @PostMapping("vehicles/delete")
    public String deleteVehicle(@RequestParam long vehicleId, RedirectAttributes redirectAttributes) {
        if (vehicleRepository.existsById(vehicleId)) {
            vehicleRepository.deleteById(vehicleId);
            redirectAttributes.addFlashAttribute("successMessage", "Автомобиль успешно удалён");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Автомобиль не найден");
        }
        return "redirect:/vehicle_brand";
    }

}
