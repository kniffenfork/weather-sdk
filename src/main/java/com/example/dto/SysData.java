package com.example.dto;

import com.example.model.UnixTimestamp;

public record SysData(
        UnixTimestamp sunrise,
        UnixTimestamp sunset
) {}
