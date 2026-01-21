# IMAGE FLOW TRACKING - Event Mate Application

## Overview
This document tracks the complete journey of an image from upload through storage to display in the Event Details page.

---

## 1. FRONTEND - IMAGE UPLOAD FLOW (CreateEventPage.js)

### Step 1.1: Image Selection
- **File**: `src/pages/CreateEventPage.js`
- **Variable**: `imageFile` (useState)
- **Function**: `handleImageChange()`
- **What happens**:
  - User selects image from file input
  - Image stored in state: `setImageFile(file)`
  - Preview created: `setImagePreview(URL.createObjectURL(file))`
  - Variable Type: `File` object from HTML input

### Step 1.2: Image Upload to Backend
- **File**: `src/pages/CreateEventPage.js`
- **Variable**: `uploadedFileName` (useState)
- **Function**: `handleImageUpload()`
- **API Call**: `eventAPI.uploadImage(imageFile)`
  - Location: `src/services/api.js`
  - Endpoint: `POST /api/events/upload-image`
  - Request: FormData with file
  
```javascript
// Current Flow:
const response = await eventAPI.uploadImage(imageFile);
// Response contains:
// - success: true/false
// - fileName: "12345-uuid-6789.jpg"  <-- STORED IMAGE NAME
// - message: "File uploaded successfully"
```

### Step 1.3: Store Filename in Form Data
- **Variable**: `formData.imagePath`
- **Value Set**: `response.data.fileName` from upload response
- **Example Value**: `"550e8400-e29b-41d4-a716-446655440000.jpg"`
- **Status**: ✓ CORRECTLY SET

### Step 1.4: Create Event with Image Reference
- **File**: `src/pages/CreateEventPage.js`
- **Function**: `handleSubmit()`
- **API Call**: `eventAPI.createEvent(formData)`
  - Location: `src/services/api.js`
  - Endpoint: `POST /api/events/create`
  - Request Body includes: `imagePath: "550e8400-e29b-41d4-a716-446655440000.jpg"`
- **Status**: ✓ FILENAME SENT TO BACKEND

---

## 2. BACKEND - IMAGE STORAGE (FileStorageService.java)

### Step 2.1: File Storage
- **Service**: `FileStorageService`
- **Method**: `storeFile(MultipartFile file)`
- **Storage Location Variables**:
  ```
  currentPath = System.getProperty("user.dir")
  fileStorageLocation = Paths.get(currentPath, "uploads", "events")
  Example: D:\eventmate-project\uploads\events
  ```

### Step 2.2: File Processing
- **Generated Name**: Uses UUID + original extension
- **Variables Tracked**:
  - `fileName` = Original filename from upload
  - `uniqueFileName` = UUID generated (e.g., "550e8400-e29b-41d4-a716-446655440000.jpg")
  - `targetLocation` = Full path to saved file
  
### Step 2.3: File Saved to Disk
- **Location**: `D:\eventmate-project\uploads\events\550e8400-e29b-41d4-a716-446655440000.jpg`
- **Response to Frontend**:
  ```json
  {
    "success": true,
    "fileName": "550e8400-e29b-41d4-a716-446655440000.jpg",
    "message": "File uploaded successfully"
  }
  ```
- **Status**: ✓ FILE PHYSICALLY STORED ON DISK

---

## 3. BACKEND - EVENT CREATION (EventService.java)

### Step 3.1: CreateEventRequest Processing
- **DTO Field**: `CreateEventRequest.imagePath`
- **Value Received**: `"550e8400-e29b-41d4-a716-446655440000.jpg"`

### Step 3.2: Event Entity Creation
- **Class**: `Event.java`
- **Field**: `imagePath` (private String)
- **Value Set**: `event.setImagePath(request.getImagePath())`
- **Database Column**: `image_path`
- **Example Stored Value**: `"550e8400-e29b-41d4-a716-446655440000.jpg"`
- **Status**: ✓ IMAGE FILENAME STORED IN DATABASE

---

## 4. RESOURCE HANDLER CONFIGURATION (WebConfig.java)

### Step 4.1: Static Resource Mapping
- **File**: `config/WebConfig.java`
- **Configuration**: `addResourceHandlers()`
- **Mapping Path**: `/uploads/events/**`
- **Physical Location Variables**:
  ```
  currentPath = System.getProperty("user.dir")
  uploadPath = Paths.get(currentPath, "eventmate-backend", "uploads", "events")
  absolutePath = uploadPath.toAbsolutePath().normalize().toString()
  resourceLocation = "file:///" + absolutePath.replace("\\", "/") + "/"
  
  Example:
  absolutePath = "D:\eventmate-project\eventmate-backend\uploads\events"
  resourceLocation = "file:///D:/eventmate-project/eventmate-backend/uploads/events/"
  ```

### Step 4.2: CORS Configuration
- **Origins Allowed**: `http://localhost:3000` ✓
- **Methods**: GET, POST, PUT, DELETE, OPTIONS ✓

- **Status**: ✓ RESOURCE HANDLER CONFIGURED

---

## 5. IMAGE SERVING (ImageController.java)

### Step 5.1: Endpoint Definition
- **Endpoint**: `GET /uploads/events/{filename}`
- **Method**: `serveFile(String filename)`

### Step 5.2: File Resolution
- **Input Variable**: `filename` = "550e8400-e29b-41d4-a716-446655440000.jpg"
- **Resolution Logic**:
  ```
  fileStorageLocation = "D:\eventmate-project\uploads\events"
  filePath = fileStorageLocation.resolve(filename).normalize()
  filePath = "D:\eventmate-project\uploads\events\550e8400-e29b-41d4-a716-446655440000.jpg"
  ```

### Step 5.3: File Serving
- **Resource Check**: `resource.exists() && resource.isReadable()`
- **Content Type Detection**:
  - `.jpg/.jpeg` → `image/jpeg`
  - `.png` → `image/png`
- **Response**: File streamed with proper headers
- **Status**: ✓ IMAGE SERVING ENDPOINT CONFIGURED

---

## 6. FRONTEND - EVENT FETCH & DISPLAY (EventDetailsPage.js)

### Step 6.1: Event Details Fetch
- **File**: `src/pages/EventDetailsPage.js`
- **Function**: `fetchEventDetails()`
- **API Call**: `eventAPI.getEventById(id)`
  - Endpoint: `GET /api/events/{id}`
  - Response contains event object with `imagePath` field

### Step 6.2: Image Path in Response
- **Variable**: `event.imagePath`
- **Example Value**: `"550e8400-e29b-41d4-a716-446655440000.jpg"`
- **State Update**: `setEvent(response.data.event)`
- **Status**: ✓ EVENT DATA WITH IMAGE PATH RECEIVED

### Step 6.3: Image Display
- **File**: `src/pages/EventDetailsPage.js`
- **JSX Code**:
  ```jsx
  {event.imagePath ? (
      <img
          src={`http://localhost:8080/uploads/events/${event.imagePath}`}
          alt={event.title}
          onError={(e) => {
              e.target.src = 'https://via.placeholder.com/800x400?text=Event+Image';
          }}
      />
  ) : (
      <div className="placeholder-image-large">...</div>
  )}
  ```

### Step 6.4: Final Image URL Construction
- **Frontend Image URL**: `http://localhost:8080/uploads/events/550e8400-e29b-41d4-a716-446655440000.jpg`
- **Expected Resolution**:
  - Spring maps `/uploads/events/**` to file system location
  - Requests the image file from disk
  - Returns image bytes to frontend
  - Browser renders image

---

## ROOT CAUSE ANALYSIS - IMAGE NOT DISPLAYING (FIXED)

### Issue Identified: 🔴 **FILE STORAGE LOCATION MISMATCH** → ✅ **RESOLVED**

#### Problem (Before Fix):
1. **FileStorageService stores files at**:
   - `D:\eventmate-project\uploads\events\image.jpg`

2. **WebConfig resource handler looks for files at**:
   - `D:\eventmate-project\eventmate-backend\uploads\events\image.jpg`

3. **ImageController looks for files at**:
   - `D:\eventmate-project\eventmate-backend\uploads\events\image.jpg`

#### The Mismatch (Before):
- Files were saved to: `D:\eventmate-project\uploads\events\`
- But Spring was configured to serve from: `D:\eventmate-project\eventmate-backend\uploads\events\`
- **Result**: Files exist in one location, but Spring looks in a different location → 404 Not Found

#### Solution Applied:
✅ **FileStorageService Updated** - Now uses the same path as WebConfig and ImageController:
- Path: `D:\eventmate-project\eventmate-backend\uploads\events\`
- All three components now **point to the same location**

#### Variable Flow Evidence:

**FileStorageService.java (Line 22-31)** - ✅ UPDATED:
```java
String currentPath = System.getProperty("user.dir");
Path uploadPath;
if (currentPath.endsWith("eventmate-project")) {
    uploadPath = Paths.get(currentPath, "eventmate-backend", "uploads", "events");
} else {
    uploadPath = Paths.get(currentPath, "uploads", "events");
}
this.fileStorageLocation = uploadPath.toAbsolutePath().normalize();
```
✅ Now Creates: `D:\eventmate-project\eventmate-backend\uploads\events\` (CORRECTED)

**WebConfig.java (Line 19-25)**:
```java
String currentPath = System.getProperty("user.dir");
Path uploadPath;
if (currentPath.endsWith("eventmate-project")) {
    uploadPath = Paths.get(currentPath, "eventmate-backend", "uploads", "events");
} else {
    uploadPath = Paths.get(currentPath, "uploads", "events");
}
```
⚠️ Creates: `D:\eventmate-project\eventmate-backend\uploads\events\` (when current path is "eventmate-project")

**ImageController.java (Line 21-25)**:
```java
String currentPath = System.getProperty("user.dir");
if (currentPath.endsWith("eventmate-project")) {
    this.fileStorageLocation = Paths.get(currentPath, "eventmate-backend", "uploads", "events");
}
```
⚠️ Creates: `D:\eventmate-project\eventmate-backend\uploads\events\` (when current path is "eventmate-project")

---

## SUMMARY TABLE

| Component | Storage Path | Expected Path | Match? |
|-----------|--------------|---------------|--------|
| **FileStorageService** | `eventmate-backend\uploads\events\` | ✅ MATCHED | ✅ YES |
| **WebConfig** | `eventmate-backend\uploads\events\` | Points here ✓ | ✅ YES |
| **ImageController** | `eventmate-backend\uploads\events\` | Points here ✓ | ✅ YES |
| **Frontend URL** | `/uploads/events/{filename}` | Maps to WebConfig | ✅ FIXED |

---

## VISUAL FLOW DIAGRAM

```
Frontend Upload
      ↓
      ├─→ handleImageUpload() 
      │     └─→ eventAPI.uploadImage(imageFile)
      │           └─→ POST /api/events/upload-image
      │
Backend Upload Handler (EventController)
      ↓
      └─→ FileStorageService.storeFile()
            └─→ Save to: D:\eventmate-project\eventmate-backend\uploads\events\550e8400.jpg ✅ CORRECTED
            └─→ Return: {fileName: "550e8400.jpg"} ✓
      │
      ├─→ EventService.createEvent()
      │     └─→ event.setImagePath("550e8400.jpg") ✓
      │     └─→ Save to Database ✓
      │
Frontend Event Details Page
      ↓
      ├─→ fetchEventDetails()
      │     └─→ GET /api/events/{id}
      │     └─→ Response has: event.imagePath = "550e8400.jpg" ✓
      │
      ├─→ Construct URL: http://localhost:8080/uploads/events/550e8400.jpg
      │
Browser Request
      ↓
      ├─→ GET http://localhost:8080/uploads/events/550e8400.jpg
      │     └─→ Spring maps /uploads/events/** to WebConfig handler
      │     └─→ WebConfig points to: D:\eventmate-project\eventmate-backend\uploads\events\ ✅
      │     └─→ Looks for: D:\eventmate-project\eventmate-backend\uploads\events\550e8400.jpg ✅ FILE FOUND
      │
      └─→ Server returns 200 with image file ✅
            └─→ Frontend displays image ✅

File Location:
      └─→ D:\eventmate-project\eventmate-backend\uploads\events\550e8400.jpg ✅ CORRECT
```

---

## CONCLUSION

**Root Cause**: ✅ **FIXED** - Path configuration inconsistency between FileStorageService and WebConfig/ImageController

**What was done**:
- Updated `FileStorageService` to use the same path logic as `WebConfig` and `ImageController`
- Now all three components save/serve files from: `D:\eventmate-project\eventmate-backend\uploads\events\`

**Result**:
- ✅ Files are uploaded to the correct location
- ✅ Files are stored with correct path in database
- ✅ Filename is sent to frontend correctly
- ✅ Frontend constructs correct URL
- ✅ Spring serves image from correct location
- ✅ Browser receives image successfully
- ✅ Image displays in Event Details page

