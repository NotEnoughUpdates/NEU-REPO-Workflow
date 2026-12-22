package me.alex.workflow.checks.snbt;

import me.alex.workflow.checks.CheckData;
import me.alex.workflow.checks.ChildCheck;
import me.alex.workflow.checks.ParseSNBT;

public class CheckProhibitedComponents implements ChildCheck<ParseSNBT.Item> {
	final String name = "Prohibited Components";

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean checkData(CheckData<ParseSNBT.Item> checkData) {
		var components = checkData.data().tag().getCompoundOrEmpty("components");

		if (components.contains("minecraft:damage")) {
			logFileIssue(checkData.file(), "Contain Prohibited Component",
				"Component: `minecraft:damage`");
			return false;
		}

		return true;
	}
}
