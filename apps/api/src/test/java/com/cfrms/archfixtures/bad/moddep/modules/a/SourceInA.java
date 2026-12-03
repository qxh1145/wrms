package com.cfrms.archfixtures.bad.moddep.modules.a;

import com.cfrms.archfixtures.bad.moddep.modules.b.TargetInB;

public class SourceInA {
	private final TargetInB target = new TargetInB();
}
