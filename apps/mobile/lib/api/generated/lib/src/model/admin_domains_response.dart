//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:cfrms_api/src/model/admin_domain_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'admin_domains_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class AdminDomainsResponse {
  /// Returns a new [AdminDomainsResponse] instance.
  AdminDomainsResponse({

    required  this.items,
  });

  @JsonKey(
    
    name: r'items',
    required: true,
    includeIfNull: false,
  )


  final List<AdminDomainItem> items;





    @override
    bool operator ==(Object other) => identical(this, other) || other is AdminDomainsResponse &&
      other.items == items;

    @override
    int get hashCode =>
        items.hashCode;

  factory AdminDomainsResponse.fromJson(Map<String, dynamic> json) => _$AdminDomainsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$AdminDomainsResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

