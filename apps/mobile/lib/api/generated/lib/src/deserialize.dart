import 'package:cfrms_api/src/model/admin_account_event_response.dart';
import 'package:cfrms_api/src/model/admin_category_item.dart';
import 'package:cfrms_api/src/model/admin_create_category_request.dart';
import 'package:cfrms_api/src/model/admin_create_domain_request.dart';
import 'package:cfrms_api/src/model/admin_create_unit_request.dart';
import 'package:cfrms_api/src/model/admin_create_user_request.dart';
import 'package:cfrms_api/src/model/admin_domain_item.dart';
import 'package:cfrms_api/src/model/admin_domains_response.dart';
import 'package:cfrms_api/src/model/admin_reset_password_request.dart';
import 'package:cfrms_api/src/model/admin_setting_item_response.dart';
import 'package:cfrms_api/src/model/admin_settings_response.dart';
import 'package:cfrms_api/src/model/admin_unit_details_response.dart';
import 'package:cfrms_api/src/model/admin_unit_management_item.dart';
import 'package:cfrms_api/src/model/admin_unit_member_response.dart';
import 'package:cfrms_api/src/model/admin_unit_option_response.dart';
import 'package:cfrms_api/src/model/admin_units_management_response.dart';
import 'package:cfrms_api/src/model/admin_units_response.dart';
import 'package:cfrms_api/src/model/admin_update_category_request.dart';
import 'package:cfrms_api/src/model/admin_update_domain_request.dart';
import 'package:cfrms_api/src/model/admin_update_setting_request.dart';
import 'package:cfrms_api/src/model/admin_update_unit_request.dart';
import 'package:cfrms_api/src/model/admin_update_user_request.dart';
import 'package:cfrms_api/src/model/admin_user_response.dart';
import 'package:cfrms_api/src/model/api_error.dart';
import 'package:cfrms_api/src/model/api_error_field.dart';
import 'package:cfrms_api/src/model/boundary_feature.dart';
import 'package:cfrms_api/src/model/boundary_feature_collection.dart';
import 'package:cfrms_api/src/model/boundary_geometry.dart';
import 'package:cfrms_api/src/model/boundary_properties.dart';
import 'package:cfrms_api/src/model/change_password_request.dart';
import 'package:cfrms_api/src/model/config_projection_response.dart';
import 'package:cfrms_api/src/model/device_token_request.dart';
import 'package:cfrms_api/src/model/health_response.dart';
import 'package:cfrms_api/src/model/job_health_summary.dart';
import 'package:cfrms_api/src/model/login_request.dart';
import 'package:cfrms_api/src/model/login_response.dart';
import 'package:cfrms_api/src/model/logout_request.dart';
import 'package:cfrms_api/src/model/me_response.dart';
import 'package:cfrms_api/src/model/officer_account_event_response.dart';
import 'package:cfrms_api/src/model/page_result_admin_account_event_response.dart';
import 'package:cfrms_api/src/model/page_result_admin_user_response.dart';
import 'package:cfrms_api/src/model/page_result_officer_account_event_response.dart';
import 'package:cfrms_api/src/model/resident_categories_response.dart';
import 'package:cfrms_api/src/model/resident_category_item.dart';
import 'package:cfrms_api/src/model/resident_consent_request.dart';
import 'package:cfrms_api/src/model/resident_consent_response.dart';
import 'package:cfrms_api/src/model/resident_domain_item.dart';
import 'package:cfrms_api/src/model/upload_response.dart';
import 'package:cfrms_api/src/model/zalo_login_request.dart';
import 'package:cfrms_api/src/model/zalo_login_response.dart';

final _regList = RegExp(r'^List<(.*)>$');
final _regSet = RegExp(r'^Set<(.*)>$');
final _regMap = RegExp(r'^Map<String,(.*)>$');

  ReturnType deserialize<ReturnType, BaseType>(dynamic value, String targetType, {bool growable= true}) {
      switch (targetType) {
        case 'String':
          return '$value' as ReturnType;
        case 'int':
          return (value is int ? value : int.parse('$value')) as ReturnType;
        case 'bool':
          if (value is bool) {
            return value as ReturnType;
          }
          final valueString = '$value'.toLowerCase();
          return (valueString == 'true' || valueString == '1') as ReturnType;
        case 'double':
          return (value is double ? value : double.parse('$value')) as ReturnType;
        case 'AdminAccountEventResponse':
          return AdminAccountEventResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminCategoryItem':
          return AdminCategoryItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminCreateCategoryRequest':
          return AdminCreateCategoryRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminCreateDomainRequest':
          return AdminCreateDomainRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminCreateUnitRequest':
          return AdminCreateUnitRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminCreateUserRequest':
          return AdminCreateUserRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminDomainItem':
          return AdminDomainItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminDomainsResponse':
          return AdminDomainsResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminResetPasswordRequest':
          return AdminResetPasswordRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminSettingItemResponse':
          return AdminSettingItemResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminSettingsResponse':
          return AdminSettingsResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitDetailsResponse':
          return AdminUnitDetailsResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitManagementItem':
          return AdminUnitManagementItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitMemberResponse':
          return AdminUnitMemberResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitOptionResponse':
          return AdminUnitOptionResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitsManagementResponse':
          return AdminUnitsManagementResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUnitsResponse':
          return AdminUnitsResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUpdateCategoryRequest':
          return AdminUpdateCategoryRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUpdateDomainRequest':
          return AdminUpdateDomainRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUpdateSettingRequest':
          return AdminUpdateSettingRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUpdateUnitRequest':
          return AdminUpdateUnitRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUpdateUserRequest':
          return AdminUpdateUserRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'AdminUserResponse':
          return AdminUserResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ApiError':
          return ApiError.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ApiErrorCode':
          
          
        case 'ApiErrorField':
          return ApiErrorField.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BoundaryFeature':
          return BoundaryFeature.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BoundaryFeatureCollection':
          return BoundaryFeatureCollection.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BoundaryGeometry':
          return BoundaryGeometry.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BoundaryProperties':
          return BoundaryProperties.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ChangePasswordRequest':
          return ChangePasswordRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ConfigProjectionResponse':
          return ConfigProjectionResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'DeviceTokenRequest':
          return DeviceTokenRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthResponse':
          return HealthResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthStatus':
          
          
        case 'HistoryActorType':
          
          
        case 'HistoryEventType':
          
          
        case 'JobHealthSummary':
          return JobHealthSummary.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'JobRunStatus':
          
          
        case 'LoginRequest':
          return LoginRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'LoginResponse':
          return LoginResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'LogoutRequest':
          return LogoutRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MeResponse':
          return MeResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'OfficerAccountEventResponse':
          return OfficerAccountEventResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PageResultAdminAccountEventResponse':
          return PageResultAdminAccountEventResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PageResultAdminUserResponse':
          return PageResultAdminUserResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PageResultOfficerAccountEventResponse':
          return PageResultOfficerAccountEventResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ResidentCategoriesResponse':
          return ResidentCategoriesResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ResidentCategoryItem':
          return ResidentCategoryItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ResidentConsentRequest':
          return ResidentConsentRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ResidentConsentResponse':
          return ResidentConsentResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ResidentDomainItem':
          return ResidentDomainItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Role':
          
          
        case 'SettingValueType':
          
          
        case 'UnitMode':
          
          
        case 'UnitType':
          
          
        case 'UploadResponse':
          return UploadResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ZaloLoginRequest':
          return ZaloLoginRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ZaloLoginResponse':
          return ZaloLoginResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        default:
          RegExpMatch? match;

          if (value is List && (match = _regList.firstMatch(targetType)) != null) {
            targetType = match![1]!; // ignore: parameter_assignments
            return value
              .map<BaseType>((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable))
              .toList(growable: growable) as ReturnType;
          }
          if (value is Set && (match = _regSet.firstMatch(targetType)) != null) {
            targetType = match![1]!; // ignore: parameter_assignments
            return value
              .map<BaseType>((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable))
              .toSet() as ReturnType;
          }
          if (value is Map && (match = _regMap.firstMatch(targetType)) != null) {
            targetType = match![1]!.trim(); // ignore: parameter_assignments
            return Map<String, BaseType>.fromIterables(
              value.keys as Iterable<String>,
              value.values.map((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable)),
            ) as ReturnType;
          }
          break;
    }
    throw Exception('Cannot deserialize');
  }