package demo.TruLodge_1.Owner;

import java.io.File;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class HotelPhotoService {

	private static final String BASE_DIR = "C:/trulodge/uploads/hotels/";

	private final HotelPhotoRepository hotelPhotoRepository;

	public HotelPhotoService(HotelPhotoRepository hotelPhotoRepository) {
		this.hotelPhotoRepository = hotelPhotoRepository;
	}

	// ================= FETCH =================

	/** Get all photos for a hotel */
	public List<HotelPhoto> findByHotelId(Long hotelId) {
		return hotelPhotoRepository.findByHotelId(hotelId);
	}

	/** Get ordered image URLs (cover first, then others) */
	public List<String> getHotelImageUrls(Long hotelId) {

		List<String> files = hotelPhotoRepository.findAllFileNames(hotelId);

		if (files == null || files.isEmpty()) {
			return List.of("/images/no-hotel.jpg");
		}

		return files.stream().map(f -> "/uploads/hotels/" + hotelId + "/" + f).toList();
	}

	// ================= UPLOAD =================

	public void savePhoto(Hotel hotel, MultipartFile file) {

		try {
			File hotelDir = new File(BASE_DIR + hotel.getId());
			if (!hotelDir.exists()) {
				hotelDir.mkdirs();
			}

			// 🔥 FIXED FILENAME LOGIC
			String original = file.getOriginalFilename();
			String ext = "";

			if (original != null && original.contains(".")) {
				ext = original.substring(original.lastIndexOf("."));
			}

			String fileName = UUID.randomUUID().toString() + ext;

			File dest = new File(hotelDir, fileName);
			file.transferTo(dest);

			HotelPhoto photo = new HotelPhoto();
			photo.setHotel(hotel);
			photo.setFileName(fileName);
			photo.setCover(false);

			hotelPhotoRepository.save(photo);

		} catch (Exception e) {
			throw new RuntimeException("Photo upload failed", e);
		}
	}
	// ================= DELETE =================

	public void deletePhoto(Long photoId) {
		hotelPhotoRepository.deleteById(photoId);
	}

	// ================= COVER PHOTO =================

	public void setCoverPhoto(Long hotelId, Long photoId) {
		hotelPhotoRepository.clearCover(hotelId);
		hotelPhotoRepository.setCover(photoId);
	}
}