package com.cfrms.api.core.lifecycle;

import java.util.Objects;
import java.util.UUID;

/**
 * Target identifier passed to {@link LifecycleCommands#assertGroupState} (AD-25 rule 3):
 * either a {@code report_group} ID directly or a {@code report} ID resolved to its group.
 */
public sealed interface GroupLookupTarget permits GroupLookupTarget.ByGroupId, GroupLookupTarget.ByReportId {

	static GroupLookupTarget byGroupId(UUID groupId) {
		return new ByGroupId(groupId);
	}

	static GroupLookupTarget byReportId(UUID reportId) {
		return new ByReportId(reportId);
	}

	record ByGroupId(UUID groupId) implements GroupLookupTarget {
		public ByGroupId {
			Objects.requireNonNull(groupId, "groupId");
		}
	}

	record ByReportId(UUID reportId) implements GroupLookupTarget {
		public ByReportId {
			Objects.requireNonNull(reportId, "reportId");
		}
	}
}
