package demo.TruLodge_1.Owner;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OwnerService {

    @Autowired
    private OwnerRepository ownerRepository;


    public void registerOwner(Owner owner) {
        if (owner.getStatus() == null) {
            owner.setStatus("PENDING"); // default when registering
        }
        ownerRepository.save(owner);
    }

    public Owner findByEmail(String email) {
        return ownerRepository.findByEmail(email);
    }

    public List<Owner> getPendingOwners() {
        return ownerRepository.findByStatus("PENDING");
    }

    public void approveOwner(Long ownerId) {
        Owner owner = ownerRepository.findById(ownerId).orElseThrow();
        owner.setStatus("APPROVED");
        ownerRepository.save(owner);
    }

    public List<Owner> getAllOwners() {
        return ownerRepository.findAll();
    }

    public void deleteOwner(Long ownerId) {
        ownerRepository.deleteById(ownerId);
    }

    public Owner findById(Long id) {
        return ownerRepository.findById(id).orElse(null);
    }
    public void deleteOwnerById(Long id) {
        ownerRepository.deleteById(id);
    }


}

