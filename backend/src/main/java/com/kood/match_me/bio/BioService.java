package com.kood.match_me.bio;

import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BioService {

    private final BioRepository bioRepository;
    private final UserRepository userRepository;

    @Transactional
    public BioDto createBiographicalData(BioDto bioGraphDto) {
        UserEntity userEntity = userRepository.findById(bioGraphDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + bioGraphDto.getUserId()));

        Bio entity = Bio.builder()
                .user(userEntity)
                .build();

        Bio savedEntity = bioRepository.save(entity);
        return mapToDto(savedEntity);
    }

    public Optional<BioDto> getBiographicalDataById(UUID biographId) {
        return bioRepository.findById(biographId)
                .map(this::mapToDto);
    }

    @Transactional
    public BioDto updateBiographicalData(UUID biographId, BioDto bioGraphDto) {
        return bioRepository.findById(biographId)
                .map(entity -> {
                    if (bioGraphDto.getUserId() != null &&
                            !entity.getUser().getId().equals(bioGraphDto.getUserId())) {
                        UserEntity userEntity = userRepository.findById(bioGraphDto.getUserId())
                                .orElseThrow(() -> new RuntimeException("User not found with id: " + bioGraphDto.getUserId()));
                        entity.setUser(userEntity);
                    }
//                    entity.setDataType(bioGraphDto.getDataType());
//                    entity.setDataValue(bioGraphDto.getDataValue());
//                    entity.setPreferenceWeight(bioGraphDto.getPreferenceWeight());
                    return mapToDto(bioRepository.save(entity));
                })
                .orElseThrow(() -> new RuntimeException("Biographical data not found with id: " + biographId));
    }

    @Transactional
    public void deleteBiographicalData(UUID biographId) {
        bioRepository.deleteById(biographId);
    }

//    @Transactional
//    public void deleteUserBiographicalDataByType(UUID userId, String dataType) {
//        bioGraphRepository.deleteByUser_UserIdAndDataType(userId, dataType);
//    }

    private BioDto mapToDto(Bio entity) {
        return BioDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
//                .dataType(entity.getDataType())
//                .dataValue(entity.getDataValue())
//                .preferenceWeight(entity.getPreferenceWeight())
//                .createdAt(entity.getCreatedAt())
                .build();
    }
}