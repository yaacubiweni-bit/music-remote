`js/main.js`







    1 window.onload = function () {
    2     // Event listener for back button (standard
      Tizen behavior)
    3     document.addEventListener('tizenhwkey', functi
      (e) {
    4         if (e.keyName === "back") {
    5             try {
    6
      tizen.application.getCurrentApplication().exit();
    7             } catch (ignore) {
    8             }
    9         }
   10     });
   11
   12     function sendCommand(command, action = null) {
   13         let message = { command: command };
   14         if (action) {
   15             message.action = action;
   16         }
   17
   18         // In a real application, you would use th
      SAP API here to send 'message'
   19         // For demonstration, we'll just log it to
      the console.
   20         console.log("Sending command via SAP:",
      JSON.stringify(message));
   21
   22         // Example of what SAP API call might look
      like (conceptual)
   23         // accessory.sendData(peerAgent,
      JSON.stringify(message));
   24         // You would need to establish peerAgent
      connection first.
   25     }
   26
   27
      document.getElementById('playPauseBtn').addEventLi
      ener('click', function() {
   28         sendCommand('play_pause'); // Or
      'play'/'pause' based on current state
   29     });
   30
   31
      document.getElementById('nextBtn').addEventListene
      'click', function() {
   32         sendCommand('next');
   33     });
   34
   35
      document.getElementById('prevBtn').addEventListene
      'click', function() {
   36         sendCommand('previous');
   37     });
   38
   39
      document.getElementById('volUpBtn').addEventListen
      ('click', function() {
   40         sendCommand('volume', 'up');
   41     });
   42
   43
      document.getElementById('volDownBtn').addEventList
      er('click', function() {
   44         sendCommand('volume', 'down');
   45     });
   46 };
