// ============================================
// Lambrk Backend - MongoDB Collection Setup
// ============================================

// Switch to chat_db database
use('chat_db');

// Create Messages collection
db.createCollection('messages');

// Create indexes for Messages collection
db.messages.createIndex({ "conversationId": 1 });
db.messages.createIndex({ "groupId": 1 });
db.messages.createIndex({ "senderId": 1 });
db.messages.createIndex({ "timestamp": -1 });
db.messages.createIndex({ "conversationId": 1, "timestamp": -1 });
db.messages.createIndex({ "groupId": 1, "timestamp": -1 });

// Create Conversations collection
db.createCollection('conversations');

// Create indexes for Conversations collection
db.conversations.createIndex({ "participant1Id": 1, "participant2Id": 1 }, { unique: true });
db.conversations.createIndex({ "participant1Id": 1 });
db.conversations.createIndex({ "participant2Id": 1 });
db.conversations.createIndex({ "lastMessageAt": -1 });

// Create Groups collection
db.createCollection('groups');

// Create indexes for Groups collection
db.groups.createIndex({ "name": 1 });
db.groups.createIndex({ "creatorId": 1 });
db.groups.createIndex({ "createdAt": -1 });
db.groups.createIndex({ "lastMessageAt": -1 });

// Create Group Members collection
db.createCollection('group_members');

// Create indexes for Group Members collection
db.group_members.createIndex({ "groupId": 1 });
db.group_members.createIndex({ "userId": 1 });
db.group_members.createIndex({ "groupId": 1, "userId": 1 }, { unique: true });

// Insert sample data if collections are empty
if (db.conversations.countDocuments() === 0) {
    db.conversations.insertMany([
        {
            _id: ObjectId(),
            participant1Id: NumberLong(1),
            participant2Id: NumberLong(2),
            createdAt: new Date(),
            lastMessageAt: new Date()
        }
    ]);
}

if (db.groups.countDocuments() === 0) {
    var groupId = ObjectId();
    db.groups.insertOne({
        _id: groupId,
        name: "General Chat",
        creatorId: NumberLong(1),
        createdAt: new Date(),
        lastMessageAt: new Date()
    });
    
    // Add members to the group
    db.group_members.insertMany([
        {
            _id: ObjectId(),
            groupId: groupId,
            userId: NumberLong(1),
            joinedAt: new Date(),
            role: "ADMIN"
        },
        {
            _id: ObjectId(),
            groupId: groupId,
            userId: NumberLong(2),
            joinedAt: new Date(),
            role: "MEMBER"
        }
    ]);
}

if (db.messages.countDocuments() === 0) {
    db.messages.insertMany([
        {
            _id: ObjectId(),
            conversationId: NumberLong(1),
            senderId: NumberLong(1),
            content: "Hello! Welcome to Lambrk chat system.",
            type: "TEXT",
            timestamp: new Date(),
            isRead: false
        },
        {
            _id: ObjectId(),
            conversationId: NumberLong(1),
            senderId: NumberLong(2),
            content: "Hi there! Thanks for the welcome.",
            type: "TEXT",
            timestamp: new Date(),
            isRead: true
        }
    ]);
}

// Verify collections were created
print("=== MongoDB Chat Database Setup Complete ===");
print("Collections created:");
db.listCollectionNames().forEach(collection => print("- " + collection));

print("\nCollection counts:");
print("Messages: " + db.messages.countDocuments());
print("Conversations: " + db.conversations.countDocuments());
print("Groups: " + db.groups.countDocuments());
print("Group Members: " + db.group_members.countDocuments());

print("\n=== Setup Complete ===");