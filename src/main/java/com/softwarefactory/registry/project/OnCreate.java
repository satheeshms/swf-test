package com.softwarefactory.registry.project;

import jakarta.validation.groups.Default;

/** Validation group for rules that apply on create only, in addition to the default rules. */
interface OnCreate extends Default {
}
