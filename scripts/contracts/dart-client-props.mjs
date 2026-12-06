/**
 * Shared dart-dio additional-properties for generate + drift-check (Story 0.6 / 0.14).
 * enumUnknownDefaultCase=true implements AD-1 rule 6 on the generated decode path
 * (unknown wire values → unknownDefaultOpenApi; shell maps that to UNKNOWN).
 */
export const dartDioAdditionalProperties = [
  'pubName=cfrms_api',
  'pubLibrary=cfrms_api.api',
  'serializationLibrary=json_serializable',
  'legacyDiscriminatorBehavior=false',
  'enumUnknownDefaultCase=true',
].join(',');
