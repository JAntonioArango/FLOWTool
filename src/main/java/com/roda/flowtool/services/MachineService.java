package com.roda.flowtool.services;

import com.roda.flowtool.entities.Machine;
import com.roda.flowtool.repository.MachineRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    @Cacheable("machines")
    public List<Machine> getAllMachines() {
        return machineRepository.findAll();
    }

    @Cacheable("machines")
    public Page<Machine> getAllMachines(Pageable pageable) {
        return machineRepository.findAll(pageable);
    }

    @CacheEvict(value = "machines", allEntries = true)
    public Machine createMachine(Machine machine) {
        return machineRepository.save(machine);
    }

    @CacheEvict(value = "machines", allEntries = true)
    public Machine updateMachine(Long id, Machine machine) {
        Machine existingMachine = findMachineById(id);
        existingMachine.setMachineName(machine.getMachineName());
        return machineRepository.save(existingMachine);
    }

    @CacheEvict(value = "machines", allEntries = true)
    public void deleteMachine(Long id) {
        Machine machine = findMachineById(id);
        machineRepository.delete(machine);
    }

    @Cacheable(value = "machines", key = "#id")
    public Machine findMachineById(Long id) {
        return machineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Machine not found with id: " + id));
    }
}
