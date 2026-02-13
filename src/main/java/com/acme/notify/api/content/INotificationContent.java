package com.acme.notify.api.content;

public sealed interface INotificationContent
        permits EmailContent, SmsContent, PushContent { }