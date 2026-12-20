//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_account_event_response.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'page_result_admin_account_event_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PageResultAdminAccountEventResponse {
  /// Returns a new [PageResultAdminAccountEventResponse] instance.
  PageResultAdminAccountEventResponse({

    required  this.items,

    required  this.page,

    required  this.pageSize,

    required  this.total,
  });

      /// Page items
  @JsonKey(
    
    name: r'items',
    required: true,
    includeIfNull: false,
  )


  final List<AdminAccountEventResponse> items;



      /// Current 1-based page number
          // minimum: 1
  @JsonKey(
    
    name: r'page',
    required: true,
    includeIfNull: false,
  )


  final int page;



      /// Requested page size
          // minimum: 1
  @JsonKey(
    
    name: r'pageSize',
    required: true,
    includeIfNull: false,
  )


  final int pageSize;



      /// Total matching items
          // minimum: 0
  @JsonKey(
    
    name: r'total',
    required: true,
    includeIfNull: false,
  )


  final int total;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PageResultAdminAccountEventResponse &&
      other.items == items &&
      other.page == page &&
      other.pageSize == pageSize &&
      other.total == total;

    @override
    int get hashCode =>
        items.hashCode +
        page.hashCode +
        pageSize.hashCode +
        total.hashCode;

  factory PageResultAdminAccountEventResponse.fromJson(Map<String, dynamic> json) => _$PageResultAdminAccountEventResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PageResultAdminAccountEventResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

