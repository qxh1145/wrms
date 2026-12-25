import 'package:image_picker/image_picker.dart';

/// Selected avatar file returned by [AvatarPickerPort].
class PickedAvatarFile {
  const PickedAvatarFile({required this.path, required this.name});

  final String path;
  final String name;
}

/// Platform-agnostic port for selecting an avatar image without requiring GPS.
abstract class AvatarPickerPort {
  Future<PickedAvatarFile?> pickFromGallery();
  Future<PickedAvatarFile?> takePhoto();
}

class ImagePickerAvatarPort implements AvatarPickerPort {
  ImagePickerAvatarPort({ImagePicker? picker})
      : _picker = picker ?? ImagePicker();

  final ImagePicker _picker;

  @override
  Future<PickedAvatarFile?> pickFromGallery() async {
    final file = await _picker.pickImage(source: ImageSource.gallery);
    if (file == null) {
      return null;
    }
    return PickedAvatarFile(path: file.path, name: file.name);
  }

  @override
  Future<PickedAvatarFile?> takePhoto() async {
    final file = await _picker.pickImage(source: ImageSource.camera);
    if (file == null) {
      return null;
    }
    return PickedAvatarFile(path: file.path, name: file.name);
  }
}
