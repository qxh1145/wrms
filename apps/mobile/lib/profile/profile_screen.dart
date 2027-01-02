import 'package:cfrms_api/cfrms_api.dart';
import 'package:material_ui/material_ui.dart';

import '../auth/auth_copy.dart';
import '../auth/auth_session.dart';
import '../auth/auth_ui.dart';
import '../auth/change_password_screen.dart';
import 'avatar_picker_port.dart';

/// Mobile-12 — officer profile screen inside the 4th tab of [ShellHomeScreen].
class ProfileScreen extends StatefulWidget {
  const ProfileScreen({
    super.key,
    required this.authSession,
    this.baseUrl,
    this.avatarPicker,
    this.isActive = true,
  });

  final AuthSession authSession;
  final String? baseUrl;
  final AvatarPickerPort? avatarPicker;
  final bool isActive;

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  static const _fullNameField = 'fullName';
  static const _yearField = 'yearOfBirth';
  static const _phoneField = 'phone';
  static const _emailField = 'email';
  static const _maxAvatarRefreshAttempts = 1;
  static final _phonePattern = RegExp(r'^\+?[0-9][0-9\s\-().]*$');
  static final _emailPattern = RegExp(
    r"^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$",
  );

  final _fullNameController = TextEditingController();
  final _yearController = TextEditingController();
  final _phoneController = TextEditingController();
  final _emailController = TextEditingController();

  final Set<String> _editedFields = <String>{};
  bool _loadingProfile = false;
  String? _profileLoadError;
  bool _savingProfile = false;
  bool _avatarBusy = false;
  bool _loggingOut = false;
  String? _profileError;
  String? _avatarError;
  int _avatarRefreshAttempts = 0;
  int _loadGeneration = 0;
  Map<String, String> _fieldErrors = const {};
  MeProfile? _lastSynced;

  bool get _busy => _savingProfile || _avatarBusy || _loggingOut;

  @override
  void initState() {
    super.initState();
    widget.authSession.addListener(_onAuthChanged);
    _syncControllers(widget.authSession.me, force: true);
    if (widget.isActive) {
      _loadProfile(isInit: true);
    }
  }

  Future<void> _loadProfile({bool isInit = false, bool force = false}) async {
    if (_loadingProfile && !force) {
      return;
    }
    final generation = ++_loadGeneration;
    final targetSession = widget.authSession;
    final profileVersion = targetSession.profileVersion;
    if (isInit) {
      _loadingProfile = true;
      _profileLoadError = null;
    } else {
      setState(() {
        _loadingProfile = true;
        _profileLoadError = null;
      });
    }
    final loaded = await targetSession.refreshProfile();
    if (!mounted ||
        generation != _loadGeneration ||
        !identical(targetSession, widget.authSession)) {
      return;
    }
    setState(() {
      _loadingProfile = false;
      _profileLoadError = loaded == null &&
              targetSession.status == AuthStatus.authenticated &&
              targetSession.profileVersion == profileVersion
          ? (targetSession.me == null
              ? AuthCopy.bootstrapFailed
              : AuthCopy.profileRefreshFailed)
          : null;
    });
  }

  @override
  void didUpdateWidget(covariant ProfileScreen oldWidget) {
    super.didUpdateWidget(oldWidget);
    final authChanged = oldWidget.authSession != widget.authSession;
    if (authChanged) {
      oldWidget.authSession.removeListener(_onAuthChanged);
      widget.authSession.addListener(_onAuthChanged);
      _avatarRefreshAttempts = 0;
      _loadingProfile = false;
      _profileLoadError = null;
      _loadGeneration++;
      _syncControllers(widget.authSession.me, force: true);
    }
    final becameActive = !oldWidget.isActive && widget.isActive;
    if (becameActive) {
      _avatarRefreshAttempts = 0;
    }
    if (becameActive || (authChanged && widget.isActive)) {
      _loadProfile(force: authChanged);
    }
  }

  @override
  void dispose() {
    widget.authSession.removeListener(_onAuthChanged);
    _fullNameController.dispose();
    _yearController.dispose();
    _phoneController.dispose();
    _emailController.dispose();
    super.dispose();
  }

  void _onAuthChanged() {
    if (!mounted) {
      return;
    }
    _syncControllers(widget.authSession.me);
    setState(() {});
  }

  void _syncControllers(MeProfile? me, {bool force = false}) {
    if (me == null) {
      return;
    }
    if (!force && identical(_lastSynced, me)) {
      return;
    }
    _lastSynced = me;
    if (force) {
      _editedFields.clear();
    }
    _setControllerIfUnedited(_fullNameField, _fullNameController, me.fullName ?? '', force: force);
    _setControllerIfUnedited(
      _yearField,
      _yearController,
      me.yearOfBirth?.toString() ?? '',
      force: force,
    );
    _setControllerIfUnedited(_phoneField, _phoneController, me.phone ?? '', force: force);
    _setControllerIfUnedited(_emailField, _emailController, me.email ?? '', force: force);
  }

  void _setControllerIfUnedited(
    String field,
    TextEditingController controller,
    String value, {
    required bool force,
  }) {
    if ((force || !_editedFields.contains(field)) && controller.text != value) {
      controller.text = value;
    }
  }

  void _handleAvatarLoadError() {
    if (!mounted ||
        !widget.isActive ||
        _loadingProfile ||
        _avatarRefreshAttempts >= _maxAvatarRefreshAttempts) {
      return;
    }
    _avatarRefreshAttempts++;
    Future<void>.microtask(() {
      if (!mounted) {
        return;
      }
      _loadProfile();
    });
  }

  String _roleLabel(Role role) {
    return switch (role) {
      Role.TASK_ASSIGNEE => 'Cán bộ phòng ban',
      Role.WARD_OFFICER => 'Cán bộ phường',
      Role.WARD_LEADER => 'Lãnh đạo',
      Role.ADMIN => 'Admin',
      Role.RESIDENT => 'Người dân',
      _ => role.name,
    };
  }

  String _initials(MeProfile? me) {
    final fullName = me?.fullName?.trim() ?? '';
    final username = me?.username?.trim() ?? '';
    final source = fullName.isNotEmpty ? fullName : username;
    if (source.isEmpty) {
      return '?';
    }
    final parts = source.split(RegExp(r'\s+'));
    return String.fromCharCode(parts.last.runes.first).toUpperCase();
  }

  String? _resolveAvatarUrl(String? rawUrl) {
    if (rawUrl == null || rawUrl.trim().isEmpty) {
      return null;
    }
    if (rawUrl.startsWith('/')) {
      final base = widget.baseUrl?.trim() ?? '';
      if (base.isEmpty) {
        return null;
      }
      final trimmedBase = base.endsWith('/') ? base.substring(0, base.length - 1) : base;
      return '$trimmedBase$rawUrl';
    }
    return rawUrl;
  }

  Map<String, String> _validate(
    String fullName,
    String rawYear,
    String rawPhone,
    String rawEmail, {
    required bool validateFullName,
    required bool validateYearOfBirth,
    required bool validatePhone,
    required bool validateEmail,
  }) {
    final errors = <String, String>{};
    if (validateFullName) {
      if (fullName.isEmpty) {
        errors[_fullNameField] = AuthCopy.fullNameRequired;
      } else if (fullName.length > 120) {
        errors[_fullNameField] = AuthCopy.fullNameMaxLength;
      }
    }
    if (validateYearOfBirth && rawYear.isNotEmpty) {
      final isFourDigits = RegExp(r'^\d{4}$').hasMatch(rawYear);
      final parsed = isFourDigits ? int.tryParse(rawYear) : null;
      final currentYear = DateTime.now().toUtc().add(const Duration(hours: 7)).year;
      if (parsed == null || parsed < 1900 || parsed > currentYear) {
        errors[_yearField] = AuthCopy.yearOfBirthInvalid;
      }
    }
    if (validatePhone && rawPhone.isNotEmpty) {
      final digits = RegExp(r'\d').allMatches(rawPhone).length;
      if (rawPhone.length > 20 ||
          !_phonePattern.hasMatch(rawPhone) ||
          digits < 7 ||
          digits > 15) {
        errors[_phoneField] = AuthCopy.phoneInvalid;
      }
    }
    if (validateEmail && rawEmail.isNotEmpty) {
      final local = rawEmail.split('@').first;
      if (rawEmail.length > 254 ||
          local.startsWith('.') ||
          local.endsWith('.') ||
          local.contains('..') ||
          !_emailPattern.hasMatch(rawEmail)) {
        errors[_emailField] = AuthCopy.emailInvalid;
      }
    }
    return errors;
  }

  Future<void> _saveProfile() async {
    if (_busy) {
      return;
    }
    final fullName = _fullNameController.text.trim();
    final rawYear = _yearController.text.trim();
    final rawPhone = _phoneController.text.trim();
    final rawEmail = _emailController.text.trim();

    final includeFullName = _editedFields.contains(_fullNameField);
    final includeYearOfBirth = _editedFields.contains(_yearField);
    final includePhone = _editedFields.contains(_phoneField);
    final includeEmail = _editedFields.contains(_emailField);
    final errors = _validate(
      fullName,
      rawYear,
      rawPhone,
      rawEmail,
      validateFullName: includeFullName,
      validateYearOfBirth: includeYearOfBirth,
      validatePhone: includePhone,
      validateEmail: includeEmail,
    );
    if (errors.isNotEmpty) {
      setState(() {
        _fieldErrors = errors;
        _profileError = null;
      });
      return;
    }

    setState(() {
      _savingProfile = true;
      _fieldErrors = const {};
      _profileError = null;
    });

    final failure = await widget.authSession.updateProfile(
      includeFullName: includeFullName,
      fullName: includeFullName ? fullName : null,
      includeYearOfBirth: includeYearOfBirth,
      yearOfBirth: rawYear.isEmpty ? null : int.parse(rawYear),
      includePhone: includePhone,
      phone: rawPhone.isEmpty ? null : rawPhone,
      includeEmail: includeEmail,
      email: rawEmail.isEmpty ? null : rawEmail,
    );

    if (!mounted) {
      return;
    }
    if (failure == null) {
      _loadGeneration++;
      _syncControllers(widget.authSession.me, force: true);
      setState(() {
        _savingProfile = false;
        _loadingProfile = false;
        _profileLoadError = null;
      });
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          const SnackBar(content: Text(AuthCopy.profileSaved)),
        );
      return;
    }
    if (failure.sessionEnded) {
      setState(() => _savingProfile = false);
      return;
    }
    setState(() {
      _savingProfile = false;
      _fieldErrors = failure.fieldErrors;
      _profileError = failure.message;
    });
  }

  Future<void> _pickAndUploadAvatar() async {
    if (_busy) {
      return;
    }
    final picker = widget.avatarPicker ?? ImagePickerAvatarPort();
    final choice = await showModalBottomSheet<String>(
      context: context,
      builder: (sheetContext) => SafeArea(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            ListTile(
              leading: const Icon(Icons.photo_library_outlined),
              title: const Text(AuthCopy.pickFromGallery),
              onTap: () => Navigator.of(sheetContext).pop('gallery'),
            ),
            ListTile(
              leading: const Icon(Icons.photo_camera_outlined),
              title: const Text(AuthCopy.takePhoto),
              onTap: () => Navigator.of(sheetContext).pop('camera'),
            ),
          ],
        ),
      ),
    );
    if (choice == null || !mounted) {
      return;
    }

    PickedAvatarFile? picked;
    try {
      picked = choice == 'camera'
          ? await picker.takePhoto()
          : await picker.pickFromGallery();
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() => _avatarError = AuthCopy.avatarUpdateFailed);
      return;
    }
    if (picked == null || !mounted) {
      return;
    }

    setState(() {
      _avatarBusy = true;
      _avatarError = null;
    });

    final failure = await widget.authSession.uploadAvatar(
      filePath: picked.path,
      fileName: picked.name,
    );
    if (!mounted) {
      return;
    }
    if (failure != null && failure.sessionEnded) {
      setState(() => _avatarBusy = false);
      return;
    }
    if (failure == null) {
      _loadGeneration++;
      _avatarRefreshAttempts = 0;
    }
    setState(() {
      _avatarBusy = false;
      if (failure == null) {
        _loadingProfile = false;
        _profileLoadError = null;
      }
      _avatarError = failure?.message ??
          (failure != null && failure.fieldErrors.isNotEmpty
              ? failure.fieldErrors.values.first
              : null);
    });
    if (failure == null) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          const SnackBar(content: Text(AuthCopy.avatarUpdated)),
        );
    }
  }

  Future<void> _deleteAvatar() async {
    if (_busy) {
      return;
    }
    setState(() {
      _avatarBusy = true;
      _avatarError = null;
    });
    final failure = await widget.authSession.deleteAvatar();
    if (!mounted) {
      return;
    }
    if (failure != null && failure.sessionEnded) {
      setState(() => _avatarBusy = false);
      return;
    }
    if (failure == null) {
      _loadGeneration++;
      _avatarRefreshAttempts = 0;
    }
    setState(() {
      _avatarBusy = false;
      if (failure == null) {
        _loadingProfile = false;
        _profileLoadError = null;
      }
      _avatarError = failure?.message ??
          (failure != null && failure.fieldErrors.isNotEmpty
              ? failure.fieldErrors.values.first
              : null);
    });
    if (failure == null) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          const SnackBar(content: Text(AuthCopy.avatarRemoved)),
        );
    }
  }

  Future<void> _openChangePassword() async {
    if (_busy) {
      return;
    }
    final changed = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => ChangePasswordScreen(authSession: widget.authSession),
      ),
    );
    if (changed == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text(AuthCopy.passwordChanged)),
      );
    }
  }

  Future<void> _logout() async {
    if (_busy) {
      return;
    }
    setState(() => _loggingOut = true);
    final error = await widget.authSession.logout();
    if (!mounted) {
      return;
    }
    if (error != null) {
      setState(() => _loggingOut = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error)),
      );
    }
  }

  void _onFieldEdited(String field) {
    _editedFields.add(field);
    if (_fieldErrors.containsKey(field)) {
      setState(() {
        _fieldErrors = Map.of(_fieldErrors)..remove(field);
      });
    }
  }

  Widget _readOnlyRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 132,
            child: Text(
              label,
              style: const TextStyle(color: AuthColors.muted, fontSize: 14),
            ),
          ),
          Expanded(
            child: Text(
              value,
              style: const TextStyle(
                color: AuthColors.ink,
                fontSize: 14,
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final me = widget.authSession.me;
    if (me == null && _loadingProfile) {
      return const Center(child: CircularProgressIndicator());
    }
    if (me == null && _profileLoadError != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              AuthCallout(icon: Icons.cancel_outlined, message: _profileLoadError!),
              const SizedBox(height: 16),
              FilledButton(
                onPressed: _loadProfile,
                child: const Text(AuthCopy.bootstrapRetry),
              ),
              const SizedBox(height: 8),
              TextButton(
                onPressed: _busy ? null : _logout,
                child: Text(_loggingOut ? AuthCopy.sending : AuthCopy.logoutButton),
              ),
            ],
          ),
        ),
      );
    }
    final avatarUrl = _resolveAvatarUrl(me?.avatarUrl);

    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(20, 16, 20, 32),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (_profileLoadError != null) ...[
            AuthCallout(
              icon: Icons.warning_amber_outlined,
              message: _profileLoadError!,
              action: TextButton(
                onPressed: _loadingProfile ? null : _loadProfile,
                child: const Text(AuthCopy.bootstrapRetry),
              ),
            ),
            const SizedBox(height: 16),
          ],
          Center(
            child: Column(
              children: [
                CircleAvatar(
                  radius: 40,
                  backgroundColor: AuthColors.fieldBorder.withValues(alpha: 0.2),
                  foregroundImage:
                      avatarUrl != null ? NetworkImage(avatarUrl) : null,
                  onForegroundImageError:
                      avatarUrl != null
                          ? (_, _) => _handleAvatarLoadError()
                          : null,
                  child: Text(
                    _initials(me),
                    style: const TextStyle(
                      fontSize: 28,
                      fontWeight: FontWeight.w700,
                      color: AuthColors.ink,
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                Wrap(
                  spacing: 12,
                  children: [
                    OutlinedButton(
                      onPressed: _busy ? null : _pickAndUploadAvatar,
                      child: const Text(AuthCopy.changeAvatarButton),
                    ),
                    if (avatarUrl != null)
                      TextButton(
                        onPressed: _busy ? null : _deleteAvatar,
                        child: const Text(AuthCopy.removeAvatarButton),
                      ),
                  ],
                ),
              ],
            ),
          ),
          if (_avatarError != null) ...[
            const SizedBox(height: 12),
            AuthCallout(icon: Icons.cancel_outlined, message: _avatarError!),
          ],
          const SizedBox(height: 20),
          _readOnlyRow(AuthCopy.usernameLabel, me?.username ?? AuthCopy.notUpdated),
          _readOnlyRow(
            AuthCopy.roleLabel,
            me != null ? _roleLabel(me.role) : AuthCopy.notUpdated,
          ),
          if (me?.role == Role.TASK_ASSIGNEE || me?.unitName != null)
            _readOnlyRow(AuthCopy.unitLabel, me?.unitName ?? AuthCopy.notUpdated),
          _readOnlyRow(AuthCopy.positionLabel, me?.position ?? AuthCopy.notUpdated),
          const SizedBox(height: 4),
          const Text(
            AuthCopy.profileAdminNote,
            style: TextStyle(color: AuthColors.muted, fontSize: 13),
          ),
          const SizedBox(height: 20),
          AuthTextField(
            label: AuthCopy.fullNameLabel,
            controller: _fullNameController,
            enabled: !_busy,
            errorText: _fieldErrors[_fullNameField],
            textInputAction: TextInputAction.next,
            keyboardType: TextInputType.name,
            autofillHints: const [AutofillHints.name],
            onChanged: (_) => _onFieldEdited(_fullNameField),
          ),
          const SizedBox(height: 16),
          AuthTextField(
            label: AuthCopy.yearOfBirthLabel,
            controller: _yearController,
            enabled: !_busy,
            errorText: _fieldErrors[_yearField],
            textInputAction: TextInputAction.next,
            keyboardType: TextInputType.number,
            onChanged: (_) => _onFieldEdited(_yearField),
          ),
          const SizedBox(height: 16),
          AuthTextField(
            label: AuthCopy.phoneLabel,
            controller: _phoneController,
            enabled: !_busy,
            errorText: _fieldErrors[_phoneField],
            textInputAction: TextInputAction.next,
            keyboardType: TextInputType.phone,
            autofillHints: const [AutofillHints.telephoneNumber],
            onChanged: (_) => _onFieldEdited(_phoneField),
          ),
          const SizedBox(height: 16),
          AuthTextField(
            label: AuthCopy.emailLabel,
            controller: _emailController,
            enabled: !_busy,
            errorText: _fieldErrors[_emailField],
            textInputAction: TextInputAction.done,
            keyboardType: TextInputType.emailAddress,
            autofillHints: const [AutofillHints.email],
            onChanged: (_) => _onFieldEdited(_emailField),
            onSubmitted: (_) => _saveProfile(),
          ),
          if (_profileError != null) ...[
            const SizedBox(height: 16),
            AuthCallout(icon: Icons.cancel_outlined, message: _profileError!),
          ],
          const SizedBox(height: 20),
          AuthPrimaryButton(
            label: _savingProfile ? AuthCopy.sending : AuthCopy.saveProfileButton,
            onPressed: _busy ? null : _saveProfile,
          ),
          const SizedBox(height: 16),
          OutlinedButton(
            onPressed: _busy ? null : _openChangePassword,
            child: const Text(AuthCopy.changePasswordButton),
          ),
          const SizedBox(height: 12),
          TextButton(
            onPressed: _busy ? null : _logout,
            child: Text(
              _loggingOut ? AuthCopy.sending : AuthCopy.logoutButton,
            ),
          ),
        ],
      ),
    );
  }
}
