import 'dart:io';

import 'package:flutter/material.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:flutter/services.dart';

Future<void> requestNotificationPermission() async {
  if (Platform.isAndroid) {
    if (await Permission.notification.isDenied) {
      await Permission.notification.request();
    }
  }
}

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await requestNotificationPermission();
  runApp(MyApp());
}

class MyApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(home: AlarmPage());
  }
}

class AlarmPage extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Alarm Clock')),
      body: Center(
        child: ElevatedButton(
          onPressed: () => _selectTime(context),
          child: Text('Set Alarm'),
        ),
      ),
    );
  }

  Future<void> _selectTime(BuildContext context) async {
    final TimeOfDay? picked = await showTimePicker(
      context: context,
      initialTime: TimeOfDay.now(),
    );

    if (picked != null) {
      final now = DateTime.now();
      final scheduledDate = DateTime(
        now.year,
        now.month,
        now.day,
        picked.hour,
        picked.minute,
      );
      _scheduleAlarm(scheduledDate);
    }
  }

  Future<void> _scheduleAlarm(DateTime scheduledDate) async {
    await setNativeAlarm(scheduledDate, intervalMillis: 15 * 60 * 100);
  }

  Future<void> setNativeAlarm(
    DateTime dateTime, {
    required int intervalMillis, // interval in milliseconds
  }) async {
    try {
      const platform = MethodChannel('alarm_channel');
      await platform.invokeMethod('setAlarm', {
        'year': dateTime.year,
        'month': dateTime.month,
        'day': dateTime.day,
        'hour': dateTime.hour,
        'minute': dateTime.minute,
        'intervalMillis': intervalMillis, // <-- Pass interval
      });
    } on PlatformException catch (e) {
      print("Failed to set alarm: '${e.message}'.");
    }
  }
}
