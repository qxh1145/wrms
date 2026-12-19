import 'package:cfrms_api/cfrms_api.dart';
import 'package:dio/dio.dart';

import '../session/session_store.dart';
import 'force_update_controller.dart';
import 'shell_interceptor.dart';

/// Builds a [CfrmsApi] client wired through the shell HTTP layer (AD-1).
class ShellApi {
  ShellApi({
    required this.baseUrl,
    required SessionStore sessionStore,
    required ForceUpdateController forceUpdate,
    void Function()? onUnauthenticated,
    Dio? dio,
  }) : dio = dio ??
            Dio(
              BaseOptions(
                baseUrl: baseUrl,
                connectTimeout: const Duration(seconds: 15),
                receiveTimeout: const Duration(seconds: 30),
              ),
            ) {
    this.dio.interceptors.insert(
      0,
      ShellInterceptor(
        sessionStore: sessionStore,
        forceUpdate: forceUpdate,
        onUnauthenticated: onUnauthenticated,
      ),
    );
    api = CfrmsApi(dio: this.dio, basePathOverride: baseUrl);
  }

  final String baseUrl;
  final Dio dio;
  late final CfrmsApi api;

  HealthApi get health => api.getHealthApi();
  AuthApi get auth => api.getAuthApi();
  MeApi get me => api.getMeApi();
  AssigneeApi get assignee => api.getAssigneeApi();
}
