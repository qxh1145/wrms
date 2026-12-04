//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'api_error_field.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ApiErrorField {
  /// Returns a new [ApiErrorField] instance.
  ApiErrorField({

    required  this.field,

    required  this.message,
  });

  @JsonKey(
    
    name: r'field',
    required: true,
    includeIfNull: false,
  )


  final String field;



  @JsonKey(
    
    name: r'message',
    required: true,
    includeIfNull: false,
  )


  final String message;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ApiErrorField &&
      other.field == field &&
      other.message == message;

    @override
    int get hashCode =>
        field.hashCode +
        message.hashCode;

  factory ApiErrorField.fromJson(Map<String, dynamic> json) => _$ApiErrorFieldFromJson(json);

  Map<String, dynamic> toJson() => _$ApiErrorFieldToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

