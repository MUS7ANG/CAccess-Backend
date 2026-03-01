package kg.nurtelekom.qacloud.service.impl;

import kg.nurtelekom.qacloud.dto.response.PageResponse;
import kg.nurtelekom.qacloud.dto.response.StoredFileUploadResponse;
import kg.nurtelekom.qacloud.enums.LogAction;
import kg.nurtelekom.qacloud.exception.BusinessException;
import kg.nurtelekom.qacloud.exception.FileNotFoundOnDiskException;
import kg.nurtelekom.qacloud.factory.StoredFileFactory;
import kg.nurtelekom.qacloud.mapper.StoredFileMapper;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;
import kg.nurtelekom.qacloud.repository.StoredFileRepository;
import kg.nurtelekom.qacloud.service.AccessLogService;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.DirectoryService;
import kg.nurtelekom.qacloud.service.FileUploadService;
import kg.nurtelekom.qacloud.service.StorageService;
import kg.nurtelekom.qacloud.util.FileNameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    private final StoredFileMapper mapper;
    private final StoredFileRepository repository;
    private final ClientService clientService;
    private final DirectoryService directoryService;
    private final StorageService storageService;
    private final StoredFileFactory fileFactory;
    private final FileNameGenerator fileNameGenerator;
    private final AccessLogService accessLogService;

    @Transactional
    @Override
    public StoredFileUploadResponse uploadSingle(
            MultipartFile file,
            Long clientId,
            String directoryName
    ) {
        UploadContext context = resolveContext(clientId, directoryName);

        return uploadSingleInternal(file, context);
    }


    @Transactional
    @Override
    public List<StoredFileUploadResponse> uploadMany(
            List<MultipartFile> files,
            Long clientId,
            String directoryName
    ) {

        UploadContext context = resolveContext(clientId, directoryName);


        List<StoredFileUploadResponse> result = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            result.add(uploadSingleInternal(file, context));
        }

        return result;
    }

    @Override
    public StoredFile getFileById(Long fileId) {

        return repository
                .findById(fileId)
                .orElseThrow(() -> new FileNotFoundOnDiskException("Файл с id: %s не найден".formatted(fileId)));
    }

    @Override
    public PageResponse<StoredFile> searchFilesForAdmin(Long fileId, String filename, LocalDate dateFrom, LocalDate dateTo, String sortBy, String sortDirection, int page, int size) {
        if (fileId == null
                && (filename == null || filename.isBlank())
                && dateFrom == null
                && dateTo == null) {

            throw new BusinessException(
                    "Укажите хотя бы один параметр для поиска файлов"
            );
        }

        return repository.searchFilesForAdmin(
                fileId, filename, dateFrom, dateTo, sortBy, sortDirection, page, size
        );
    }

    @Transactional
    @Override
    public void hardDeleteFile(Long fileId) {

        StoredFile file = repository.findById(fileId)
                .orElseThrow(() -> new BusinessException("Файл не найден"));

        if (!file.isDeleted()) {
            throw new BusinessException("Невозможно полностью удалить файл. Сначала переместите его в архив.");
        }

        storageService.deleteFile(Path.of(file.getPath()));
        repository.hardDeleteById(fileId);

        accessLogService.logAction(
                LogAction.HARD_DELETE_FILE,
                "file_id:" + fileId,
                true,
                "Файл успешно полностью удален"
        );
    }

    private StoredFile createAndPersist(
            MultipartFile file,
            Client client,
            Directory directory,
            String fullPath,
            String storedFilename
    ) {

        StoredFile storedFile = fileFactory.createStoredFile(file, client, directory, fullPath, storedFilename);

        StoredFile saved = repository.create(storedFile);
        saved.setClient(client);
        saved.setDirectory(directory);

        return saved;
    }

    private StoredFileUploadResponse uploadSingleInternal(
            MultipartFile file,
            UploadContext context
    ) {


        String storedFilename = fileNameGenerator.generateStoredFilename(file.getOriginalFilename());

        Path targetPath = context.dirPath.resolve(storedFilename);

        StoredFile storedFile = createAndPersist(
                file,
                context.client,
                context.directory,
                targetPath.toString(),
                storedFilename
        );

        storageService.saveFile(file, targetPath);

        accessLogService.logAction(
                LogAction.UPLOAD_FILE,
                "file_name:" + file.getOriginalFilename() + ",client_id:" + context.client.getId(),
                true,
                "Файл успешно загружен"
        );

        return mapper.toDto(storedFile);
    }



    private UploadContext resolveContext(Long clientId, String directoryName) {
        Long effectiveClientId = clientService.resolveEffectiveClientId(clientId);
        Client client = clientService.getClientEntityById(effectiveClientId);
        Directory directory = directoryService.getUploadTargetDirectory(directoryName, effectiveClientId);
        Path dirPath = storageService.createDirectoryForClient(client, directory);

        return new UploadContext(client, directory, dirPath);
    }

    private record UploadContext(Client client, Directory directory, Path dirPath) {
    }
}